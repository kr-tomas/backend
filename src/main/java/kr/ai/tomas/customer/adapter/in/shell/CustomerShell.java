package kr.ai.tomas.customer.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.shell.core.command.CommandContext;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class CustomerShell {
	private final FindCustomerUseCase findCustomerUseCase;
	private final ManageCustomerUseCase manageCustomerUseCase;
	private final ShellOutput shellOutput;

	@Command(name = "customer register", description = "닉네임과 이메일로 고객을 등록합니다.")
	public String registerCustomer(
		@Option(longName = "nickname", required = true) final String nickname,
		@Option(longName = "email", required = true) final String emailAddress
	) {
		return manageCustomerUseCase.registerCustomer(
			new ManageCustomerCommand.RegisterCustomer(nickname, emailAddress)).value();
	}

	@Command(name = "customer find", description = "고객 등록 정보를 조회합니다.")
	public String findCustomer(
		@Option(longName = "customer-id", required = true) final String customerId
	) {
		return shellOutput.print(findCustomerUseCase.findCustomer(ObjectId.of(customerId)));
	}

	@Command(name = "customer broker-register", description = "고객의 증권사 인증정보를 등록합니다.")
	public String registerBroker(
		@Option(longName = "customer-id", required = true) final String customerId,
		@Option(longName = "broker", required = true) final String brokerCode,
		@Option(longName = "client-id", required = true) final String clientId,
		final CommandContext commandContext
	) throws Exception {
		final String clientSecret = new String(commandContext.inputReader().readPassword("Client secret: "));
		manageCustomerUseCase.registerBroker(ManageCustomerCommand.RegisterBroker.builder()
			.customerId(ObjectId.of(customerId))
			.brokerCode(brokerCode)
			.clientId(clientId)
			.clientSecret(clientSecret)
			.build());
		return "OK";
	}

	@Command(name = "customer llm-register", description = "고객의 LLM API 설정을 등록합니다.")
	public String registerLlm(
		@Option(longName = "customer-id", required = true) final String customerId,
		@Option(longName = "provider", required = true) final String provider,
		@Option(longName = "model", required = true) final String model,
		final CommandContext commandContext
	) throws Exception {
		final String apiKey = new String(commandContext.inputReader().readPassword("API key: "));
		manageCustomerUseCase.registerLlm(ManageCustomerCommand.RegisterLlm.builder()
			.customerId(ObjectId.of(customerId))
			.provider(provider)
			.apiKey(apiKey)
			.model(model)
			.build());
		return "OK";
	}

	@Command(name = "customer auto-trading-llm", description = "자동매매에 사용할 LLM을 선택합니다.")
	public String changeAutoTradingLlm(
		@Option(longName = "customer-id", required = true) final String customerId,
		@Option(longName = "provider", required = true) final String provider
	) {
		manageCustomerUseCase.changeAutoTradingLlm(ManageCustomerCommand.ChangeAutoTradingLlm.builder()
			.customerId(ObjectId.of(customerId))
			.provider(provider)
			.build());
		return "OK";
	}

	@Command(name = "customer scheduled-job", description = "고객의 정기 작업 구독을 변경합니다.")
	public String changeScheduledJobSubscription(
		@Option(longName = "customer-id", required = true) final String customerId,
		@Option(longName = "job-type", required = true) final ScheduledJobType jobType,
		@Option(longName = "enabled", required = true) final boolean enabled
	) {
		manageCustomerUseCase.changeScheduledJobSubscription(
			ManageCustomerCommand.ChangeScheduledJobSubscription.builder()
				.customerId(ObjectId.of(customerId))
				.jobType(jobType)
				.enabled(enabled)
				.build());
		return "OK";
	}
}
