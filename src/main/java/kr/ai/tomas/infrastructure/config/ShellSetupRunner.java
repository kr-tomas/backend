package kr.ai.tomas.infrastructure.config;

import java.util.Arrays;
import java.util.Optional;

import org.jline.reader.LineReader;
import org.jline.terminal.Terminal;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.CustomerResult;
import lombok.RequiredArgsConstructor;

	/** 실행 시 등록 상태를 출력하고 누락된 필수 설정을 대화형으로 등록합니다. */
@Order(Ordered.HIGHEST_PRECEDENCE)
@NonProductionProfile
@RequiredArgsConstructor
public class ShellSetupRunner implements ApplicationRunner {
	private static final String TOSS = "TOSS";
	private final FindCustomerConfigurationUseCase findConfigurationUseCase;
	private final ManageCustomerUseCase manageCustomerUseCase;
	private final LineReader lineReader;
	private final Terminal terminal;

	@Override
	public void run(final @NonNull ApplicationArguments arguments) {
		final Optional<CustomerResult> customer = findConfigurationUseCase.findLatestCustomer();
		var broker = findConfigurationUseCase.findBrokerCredential(TOSS);
		var autoTrading = findConfigurationUseCase.findAutoTradingSetting();
		final ObjectId configuredCustomerId = customer.map(CustomerResult::customerId).orElse(null);
		final var llm = autoTrading.flatMap(setting -> findConfigurationUseCase.findLlmSetting(setting.provider()))
			.filter(setting -> setting.customerId().equals(configuredCustomerId));
		printStatus(customer.isPresent(), broker.filter(setting -> setting.customerId().equals(configuredCustomerId)).isPresent(),
			llm.isPresent());
		if (customer.isPresent() && broker.isPresent() && autoTrading.isPresent()
			&& configuredCustomerId.equals(broker.get().customerId())
			&& configuredCustomerId.equals(autoTrading.get().customerId())
			&& llm.isPresent()) {
			return;
		}

		terminal.writer().println("누락된 설정을 등록합니다.");
		ObjectId customerId = customer.map(CustomerResult::customerId)
			.orElseGet(this::registerCustomer);
		if (broker.isEmpty() || !broker.get().customerId().equals(customerId)) {
			broker = Optional.of(registerToss(customerId));
		}
		customerId = broker.get().customerId();
		final ObjectId setupCustomerId = customerId;
		final LlmProvider provider = selectProvider(autoTrading
			.filter(setting -> setting.customerId().equals(setupCustomerId))
			.map(setting -> setting.provider())
			.orElse(null));
		final var selectedLlm = findConfigurationUseCase.findLlmSetting(provider.name());
		if (selectedLlm.isEmpty() || !selectedLlm.get().customerId().equals(customerId)) {
			registerLlm(customerId, provider);
		}
		if (autoTrading.isEmpty() || !autoTrading.get().customerId().equals(customerId)
			|| !autoTrading.get().provider().equals(provider.name())) {
			manageCustomerUseCase.changeAutoTradingLlm(new ManageCustomerCommand.ChangeAutoTradingLlm(
				customerId, provider.name()));
		}
		terminal.writer().println("초기 설정이 완료되었습니다.\n");
		terminal.flush();
	}

	private void printStatus(final boolean email, final boolean broker, final boolean llm) {
		terminal.writer().println("\n현재 설정 상태");
		terminal.writer().println("1. EMAIL: " + status(email));
		terminal.writer().println("2. 증권사 토큰: " + status(broker));
		terminal.writer().println("3. LLM: " + status(llm));
		terminal.flush();
	}

	private String status(final boolean registered) {
		return registered ? "등록됨" : "미등록";
	}

	private ObjectId registerCustomer() {
		return manageCustomerUseCase.registerCustomer(new ManageCustomerCommand.RegisterCustomer(
			readRequired("고객 이메일: ")));
	}

	private BrokerCredentialResult registerToss(final ObjectId customerId) {
		manageCustomerUseCase.registerBroker(new ManageCustomerCommand.RegisterBroker(
			customerId, TOSS, readRequired("Toss client ID: "), readSecret("Toss client secret: ")));
		return findConfigurationUseCase.findLatestBrokerCredential(TOSS);
	}

	private void registerLlm(final ObjectId customerId, final LlmProvider provider) {
		manageCustomerUseCase.registerLlm(new ManageCustomerCommand.RegisterLlm(
			customerId, provider.name(), readSecret(provider + " API key: "), readRequired("모델: ")));
	}

	private LlmProvider selectProvider(final String configuredProvider) {
		if (configuredProvider != null) {
			return LlmProvider.from(configuredProvider);
		}
		terminal.writer().println("LLM 선택: " + Arrays.toString(LlmProvider.values()));
		return LlmProvider.from(readRequired("자동매매 LLM: "));
	}

	private String readRequired(final String prompt) {
		String value;
		do {
			value = lineReader.readLine(prompt).trim();
		} while (value.isEmpty());
		return value;
	}

	private String readSecret(final String prompt) {
		String value;
		do {
			value = lineReader.readLine(prompt, '*').trim();
		} while (value.isEmpty());
		return value;
	}
}
