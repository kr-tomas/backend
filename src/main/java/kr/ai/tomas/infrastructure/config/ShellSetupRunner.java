package kr.ai.tomas.infrastructure.config;

import java.util.Optional;

import org.jline.terminal.Terminal;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.result.CustomerResult;
import lombok.RequiredArgsConstructor;

/** 실행 시 필수 설정 상태와 등록 명령을 출력합니다. */
@Order(Ordered.HIGHEST_PRECEDENCE)
@NonProductionProfile
@RequiredArgsConstructor
public class ShellSetupRunner implements ApplicationRunner {
	private static final String TOSS = "TOSS";
	private final FindCustomerConfigurationUseCase findConfigurationUseCase;
	private final Terminal terminal;

	@Override
	public void run(final @NonNull ApplicationArguments arguments) {
		final Optional<CustomerResult> customer = findConfigurationUseCase.findLatestCustomer();
		final var broker = findConfigurationUseCase.findBrokerCredential(TOSS);
		final var autoTrading = findConfigurationUseCase.findAutoTradingSetting();
		final ObjectId configuredCustomerId = customer.map(CustomerResult::customerId).orElse(null);
		final var llm = autoTrading.flatMap(setting -> findConfigurationUseCase.findLlmSetting(setting.provider()))
			.filter(setting -> setting.customerId().equals(configuredCustomerId));
		final boolean emailRegistered = customer.isPresent();
		final boolean brokerRegistered = broker.filter(setting -> setting.customerId().equals(configuredCustomerId)).isPresent();
		printStatus(emailRegistered, brokerRegistered, llm.isPresent());
		printCommands(emailRegistered, brokerRegistered, llm.isPresent(), configuredCustomerId);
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

	private void printCommands(
		final boolean email,
		final boolean broker,
		final boolean llm,
		final ObjectId customerId
	) {
		if (email && broker && llm) {
			return;
		}
		terminal.writer().println("\n등록 명령");
		if (!email) {
			terminal.writer().println("- EMAIL: customer register --email <email>");
			terminal.writer().println("  등록 후 출력된 customerId를 아래 명령에 사용하세요.");
		}
		final String id = customerId == null ? "<customer-id>" : customerId.value();
		if (!broker) {
			terminal.writer().println("- 증권사 토큰: customer broker-register --customer-id " + id
				+ " --broker TOSS --client-id <client-id>");
		}
		if (!llm) {
			terminal.writer().println("- LLM: customer llm-register --customer-id " + id
				+ " --provider <CHATGPT|CLAUDE|GEMINI> --model <model>");
			terminal.writer().println("- 자동매매 LLM: customer auto-trading-llm --customer-id " + id
				+ " --provider <CHATGPT|CLAUDE|GEMINI>");
		}
		terminal.flush();
	}
}
