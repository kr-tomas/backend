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
import lombok.RequiredArgsConstructor;

/** 최초 실행 시 필수 증권사와 LLM 설정을 대화형으로 등록합니다. */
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
		var broker = findConfigurationUseCase.findBrokerCredential(TOSS);
		var autoTrading = findConfigurationUseCase.findAutoTradingSetting();
		final ObjectId configuredCustomerId = broker.map(BrokerCredentialResult::customerId).orElse(null);
		if (broker.isPresent() && autoTrading.isPresent()
			&& broker.get().customerId().equals(autoTrading.get().customerId())
			&& findConfigurationUseCase.findLlmSetting(autoTrading.get().provider())
				.filter(setting -> setting.customerId().equals(configuredCustomerId))
				.isPresent()) {
			return;
		}

		terminal.writer().println("\n필수 자동매매 설정이 없습니다. 초기 설정을 시작합니다.");
		ObjectId customerId = broker.map(BrokerCredentialResult::customerId)
			.orElseGet(this::registerCustomer);
		if (broker.isEmpty()) {
			broker = Optional.of(registerToss(customerId));
		}
		customerId = broker.get().customerId();
		final ObjectId setupCustomerId = customerId;
		final LlmProvider provider = selectProvider(autoTrading
			.filter(setting -> setting.customerId().equals(setupCustomerId))
			.map(setting -> setting.provider())
			.orElse(null));
		final var llm = findConfigurationUseCase.findLlmSetting(provider.name());
		if (llm.isEmpty() || !llm.get().customerId().equals(customerId)) {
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
