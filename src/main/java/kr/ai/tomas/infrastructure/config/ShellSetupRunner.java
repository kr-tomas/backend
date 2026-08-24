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
import kr.ai.tomas.common.shell.ShellCustomerContext;
import kr.ai.tomas.common.shell.ShellPanel;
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
	private final ShellCustomerContext shellCustomerContext;
	private final LineReader lineReader;
	private final Terminal terminal;

	@Override
	public void run(final @NonNull ApplicationArguments arguments) {
		final CustomerResult customer = findConfigurationUseCase.findLatestCustomer().orElseGet(this::registerCustomer);
		final ObjectId configuredCustomerId = customer.customerId();
		shellCustomerContext.use(configuredCustomerId, customer.nickname());
		final var autoTrading = findConfigurationUseCase.findAutoTradingSetting(configuredCustomerId);
		final var llm = autoTrading.flatMap(setting ->
			findConfigurationUseCase.findLlmSetting(configuredCustomerId, setting.provider()));
		final boolean brokerRegistered = findConfigurationUseCase.findBrokerCredential(configuredCustomerId, TOSS)
			.isPresent();
		printStatus(customer, new Settings(brokerRegistered, llm.isPresent()));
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

	private void printStatus(final CustomerResult customer, final Settings settings) {
		final ShellPanel panel = ShellPanel.titled("Welcome back, " + customer.nickname() + "!")
			.status("EMAIL", true)
			.status("증권사 토큰", settings.broker())
			.status("LLM", settings.llm());
		appendCommands(panel, settings);
		terminal.writer().println();
		terminal.writer().println(panel.render(terminal));
		terminal.flush();
	}

	private void appendCommands(final ShellPanel panel, final Settings settings) {
		if (settings.broker() && settings.llm()) {
			return;
		}
		panel.section("등록 명령");
		if (!settings.broker()) {
			panel.row("증권사 토큰", "customer broker-register");
		}
		if (!settings.llm()) {
			panel.row("LLM", "customer llm-register");
			panel.row("자동매매 LLM", "customer auto-trading-llm");
		}
	}

	private record Settings(boolean broker, boolean llm) {
	}
}
