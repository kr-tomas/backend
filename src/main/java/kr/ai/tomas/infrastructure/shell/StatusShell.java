package kr.ai.tomas.infrastructure.shell;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.jline.terminal.Terminal;
import org.springframework.shell.core.command.annotation.Command;

import kr.ai.tomas.account.application.port.in.CountAccountUseCase;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.shell.ShellCustomerContext;
import kr.ai.tomas.common.shell.ShellPanel;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

/** 고객과 외부 연동 설정 상태를 패널로 출력합니다. */
@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class StatusShell {
	private static final String TOSS = "TOSS";
	private static final String TITLE = "TOMAS 설정 상태";
	private static final List<String> BROKERS = List.of("TOSS", "KIWOOM", "KOREA_INVESTMENT");
	private static final List<String> LLM_PROVIDERS = List.of("CHATGPT", "CLAUDE", "GEMINI");

	private final FindCustomerConfigurationUseCase findConfigurationUseCase;
	private final FindCustomerUseCase findCustomerUseCase;
	private final CountAccountUseCase countAccountUseCase;
	private final ShellCustomerContext shellCustomerContext;
	private final Terminal terminal;

	/** 현재 설정 상태와 누락된 설정의 등록 명령을 출력합니다. */
	@Command(name = "status", description = "현재 고객과 외부 연동 설정 상태를 조회합니다.")
	public String status() {
		final CustomerResult customer;
		try {
			customer = findCustomerUseCase.findCustomer(shellCustomerContext.customerId());
		} catch (IllegalStateException exception) {
			return unconfiguredStatus().render(terminal);
		}
		return configuredStatus(customer).render(terminal);
	}

	private ShellPanel configuredStatus(final CustomerResult customer) {
		final Map<String, Boolean> brokers = registrationStatus(BROKERS,
			broker -> customer.brokers().stream().anyMatch(registered -> registered.brokerCode().equals(broker)));
		final Map<String, Boolean> llms = registrationStatus(LLM_PROVIDERS,
			provider -> isLlmRegistered(provider, customer));
		final Optional<AutoTradingSettingResult> autoTrading =
			findConfigurationUseCase.findAutoTradingSetting(customer.customerId());
		final ShellPanel panel = ShellPanel.titled(TITLE)
			.row("고객", customer.nickname())
			.row("고객 ID", customer.customerId().value())
			.status("EMAIL", true)
			.row("등록 계좌", countAccountUseCase.countBrokerageAccounts() + "개")
			.section("증권사 인증정보");
		BROKERS.forEach(broker -> panel.status(broker, brokers.get(broker)));
		panel.section("LLM 설정");
		LLM_PROVIDERS.forEach(provider -> panel.status(provider, llms.get(provider)));
		appendAutoTrading(panel, autoTrading);
		appendScheduledJobs(panel, customer);
		appendCommands(panel, missingCommands(customer, new Registrations(brokers, llms, autoTrading)));
		return panel;
	}

	private void appendAutoTrading(final ShellPanel panel, final Optional<AutoTradingSettingResult> autoTrading) {
		autoTrading.map(AutoTradingSettingResult::provider)
			.ifPresentOrElse(provider -> panel.row("자동매매 선택", provider),
				() -> panel.status("자동매매 선택", false));
	}

	private void appendScheduledJobs(final ShellPanel panel, final CustomerResult customer) {
		panel.section("정기 작업");
		for (final ScheduledJobType jobType : ScheduledJobType.values()) {
			panel.status(jobType.name(), customer.scheduledJobs().stream()
				.anyMatch(job -> job.jobType() == jobType && job.enabled()));
		}
	}

	private List<CommandHint> missingCommands(final CustomerResult customer, final Registrations registrations) {
		final List<CommandHint> hints = new ArrayList<>();
		if (!registrations.brokers().get(TOSS)) {
			hints.add(new CommandHint("증권사", "customer broker-register"));
		}
		if (registrations.llms().containsValue(false)) {
			hints.add(new CommandHint("LLM", "customer llm-register"));
		}
		if (registrations.autoTrading().isEmpty()) {
			hints.add(new CommandHint("자동매매 LLM", "customer auto-trading-llm"));
		}
		if (customer.scheduledJobs().stream().noneMatch(CustomerResult.ScheduledJob::enabled)) {
			hints.add(new CommandHint("정기 작업", "customer scheduled-job"));
		}
		return hints;
	}

	private void appendCommands(final ShellPanel panel, final List<CommandHint> hints) {
		if (hints.isEmpty()) {
			return;
		}
		panel.section("등록 명령");
		hints.forEach(hint -> panel.row(hint.label(), hint.command()));
	}

	private ShellPanel unconfiguredStatus() {
		return ShellPanel.titled(TITLE)
			.status("고객", false)
			.section("등록 명령")
			.row("고객", "customer register");
	}

	private boolean isLlmRegistered(final String provider, final CustomerResult customer) {
		return findConfigurationUseCase.findLlmSetting(customer.customerId(), provider).isPresent();
	}

	private Map<String, Boolean> registrationStatus(
		final List<String> names,
		final Function<String, Boolean> registered
	) {
		return names.stream().collect(Collectors.toMap(Function.identity(), registered,
			(first, second) -> first, LinkedHashMap::new));
	}

	private record Registrations(
		Map<String, Boolean> brokers,
		Map<String, Boolean> llms,
		Optional<AutoTradingSettingResult> autoTrading
	) {
	}

	private record CommandHint(String label, String command) {
	}
}
