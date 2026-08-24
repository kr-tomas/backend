package kr.ai.tomas.customer.adapter.in.shell;

import java.util.stream.IntStream;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellCustomerContext;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class CustomerShell {
	private final FindCustomerUseCase findCustomerUseCase;
	private final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;
	private final ManageCustomerUseCase manageCustomerUseCase;
	private final ShellCustomerContext shellCustomerContext;
	private final ShellInput shellInput;
	private final ShellOutput shellOutput;

	@Command(name = "customer register", description = "닉네임과 이메일로 고객을 등록합니다.")
	public String registerCustomer() {
		final ObjectId customerId = manageCustomerUseCase.registerCustomer(
			new ManageCustomerCommand.RegisterCustomer(
				shellInput.required("닉네임"), shellInput.required("이메일")));
		final var customer = findCustomerUseCase.findCustomer(customerId);
		shellCustomerContext.use(customerId, customer.nickname());
		return shellOutput.print(customerId);
	}

	@Command(name = "customer find", description = "고객 등록 정보를 조회합니다.")
	public String findCustomer() {
		return shellOutput.print(findCustomerUseCase.findCustomer(customerId()));
	}

	@Command(name = "customer use", description = "현재 Shell에서 사용할 고객을 선택합니다.")
	public String useCustomer() {
		final var customers = findCustomerUseCase.findCustomers();
		if (customers.isEmpty()) {
			return shellOutput.print("등록된 고객이 없습니다. customer register를 먼저 실행하세요.");
		}
		final ObjectId customerId = ObjectId.of(shellInput.select("사용할 고객", IntStream.range(0, customers.size())
			.mapToObj(index -> SelectItem.of((index + 1) + ". " + customers.get(index).nickname()
				+ " / " + customers.get(index).emailAddress(), customers.get(index).customerId().value()))
			.toList()));
		final var customer = findCustomerUseCase.findCustomer(customerId);
		shellCustomerContext.use(customerId, customer.nickname());
		return shellOutput.print(customer);
	}

	@Command(name = "customer current", description = "현재 Shell에서 선택한 고객을 조회합니다.")
	public String currentCustomer() {
		return shellOutput.print(findCustomerUseCase.findCustomer(customerId()));
	}

	@Command(name = "customer broker-register", description = "고객의 증권사 인증정보를 등록합니다.")
	public String registerBroker() {
		final String brokerCode = shellInput.select("등록할 증권사", brokerItems());
		manageCustomerUseCase.registerBroker(ManageCustomerCommand.RegisterBroker.builder()
			.customerId(customerId())
			.brokerCode(brokerCode)
			.clientId(shellInput.required("Client ID"))
			.clientSecret(shellInput.secret("Client secret"))
			.build());
		return shellOutput.print(null);
	}

	@Command(name = "customer llm-register", description = "고객의 LLM API 설정을 등록합니다.")
	public String registerLlm() {
		final String provider = shellInput.select("등록할 LLM", llmItems());
		manageCustomerUseCase.registerLlm(ManageCustomerCommand.RegisterLlm.builder()
			.customerId(customerId())
			.provider(provider)
			.apiKey(shellInput.secret("API key"))
			.model(shellInput.required("모델"))
			.build());
		return shellOutput.print(null);
	}

	@Command(name = "customer auto-trading-llm", description = "자동매매에 사용할 LLM을 선택합니다.")
	public String changeAutoTradingLlm() {
		manageCustomerUseCase.changeAutoTradingLlm(ManageCustomerCommand.ChangeAutoTradingLlm.builder()
			.customerId(customerId())
			.provider(shellInput.select("자동매매 LLM", llmItems()))
			.build());
		return shellOutput.print(null);
	}

	@Command(name = "customer scheduled-job", description = "고객의 정기 작업 구독을 변경합니다.")
	public String changeScheduledJobSubscription() {
		manageCustomerUseCase.changeScheduledJobSubscription(
			ManageCustomerCommand.ChangeScheduledJobSubscription.builder()
				.customerId(customerId())
				.jobType(ScheduledJobType.valueOf(shellInput.select("정기 작업", "MACROECONOMIC_REPORT")))
				.enabled(Boolean.parseBoolean(shellInput.select("사용 여부", "true", "false")))
				.build());
		return shellOutput.print(null);
	}

	private ObjectId customerId() {
		return shellCustomerContext.customerId();
	}

	private java.util.List<SelectItem> brokerItems() {
		return java.util.List.of(
			brokerItem("토스증권", "TOSS", true),
			brokerItem("키움증권", "KIWOOM", false),
			brokerItem("한국투자증권", "KOREA_INVESTMENT", false));
	}

	private SelectItem brokerItem(final String name, final String code, final boolean supported) {
		final boolean registered = findCustomerConfigurationUseCase.findBrokerCredential(customerId(), code).isPresent();
		return SelectItem.of(name + (registered ? " (등록됨)" : supported ? " (필수)" : " (준비중)"), code,
			supported, false);
	}

	private java.util.List<SelectItem> llmItems() {
		return java.util.List.of("CHATGPT", "CLAUDE", "GEMINI").stream()
			.map(provider -> SelectItem.of(provider
				+ (findCustomerConfigurationUseCase.findLlmSetting(customerId(), provider).isPresent()
					? " (등록됨)" : ""), provider))
			.toList();
	}
}
