package kr.ai.tomas.infrastructure.config;

import org.jline.reader.LineReader;
import org.jline.terminal.Terminal;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.result.CustomerResult;
import lombok.RequiredArgsConstructor;

/** 실행 시 필수 설정 상태와 등록 명령을 출력합니다. */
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
		final CustomerResult customer = findConfigurationUseCase.findLatestCustomer().orElseGet(this::registerCustomer);
		final var broker = findConfigurationUseCase.findBrokerCredential(TOSS);
		final var autoTrading = findConfigurationUseCase.findAutoTradingSetting();
		final ObjectId configuredCustomerId = customer.customerId();
		final var llm = autoTrading.flatMap(setting -> findConfigurationUseCase.findLlmSetting(setting.provider()))
			.filter(setting -> setting.customerId().equals(configuredCustomerId));
		final boolean brokerRegistered = broker.filter(setting -> setting.customerId().equals(configuredCustomerId)).isPresent();
		printWelcome(customer.nickname(), brokerRegistered, llm.isPresent());
		printCommands(brokerRegistered, llm.isPresent(), configuredCustomerId);
	}

	private CustomerResult registerCustomer() {
		final String nickname = readRequired("사용할 닉네임: ");
		final String email = readRequired("고객 이메일: ");
		final ObjectId customerId = manageCustomerUseCase.registerCustomer(
			new ManageCustomerCommand.RegisterCustomer(nickname, email));
		return new CustomerResult(customerId, nickname, email, java.util.List.of(), java.util.List.of());
	}

	private String readRequired(final String prompt) {
		String value;
		do {
			value = lineReader.readLine(prompt).trim();
		} while (value.isBlank());
		return value;
	}

	private void printWelcome(final String nickname, final boolean broker, final boolean llm) {
		terminal.writer().println();
		terminal.writer().println("╭────────────────────────────────────────────────────────╮");
		terminal.writer().println("│ Welcome back, " + nickname + "!");
		terminal.writer().println("│");
		terminal.writer().println("│ 1. EMAIL: 등록됨");
		terminal.writer().println("│ 2. 증권사 토큰: " + status(broker));
		terminal.writer().println("│ 3. LLM: " + status(llm));
		terminal.writer().println("╰────────────────────────────────────────────────────────╯");
		terminal.flush();
	}

	private String status(final boolean registered) {
		return registered ? "등록됨" : "미등록";
	}

	private void printCommands(
		final boolean broker,
		final boolean llm,
		final ObjectId customerId
	) {
		if (broker && llm) {
			return;
		}
		terminal.writer().println("\n등록 명령");
		final String id = customerId.value();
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
