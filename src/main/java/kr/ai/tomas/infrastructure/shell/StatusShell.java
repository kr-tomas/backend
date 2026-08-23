package kr.ai.tomas.infrastructure.shell;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.shell.core.command.annotation.Command;

import kr.ai.tomas.account.application.port.in.CountAccountUseCase;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class StatusShell {
	private static final String TOSS = "TOSS";
	private static final List<String> BROKERS = List.of("TOSS", "KIWOOM", "KOREA_INVESTMENT");
	private static final List<String> LLM_PROVIDERS = List.of("CHATGPT", "CLAUDE", "GEMINI");

	private final FindCustomerConfigurationUseCase findConfigurationUseCase;
	private final CountAccountUseCase countAccountUseCase;

	@Command(name = "status", description = "현재 고객과 외부 연동 설정 상태를 조회합니다.")
	public String status() {
		return findConfigurationUseCase.findLatestCustomer()
			.map(this::configuredStatus)
			.orElseGet(this::unconfiguredStatus);
	}

	private String configuredStatus(final CustomerResult customer) {
		final ObjectId customerId = customer.customerId();
		final Map<String, Boolean> brokers = registrationStatus(BROKERS,
			broker -> customer.brokers().stream().anyMatch(registered -> registered.brokerCode().equals(broker)));
		final Map<String, Boolean> llms = registrationStatus(LLM_PROVIDERS,
			provider -> findConfigurationUseCase.findLlmSetting(provider)
				.filter(setting -> setting.customerId().equals(customerId)).isPresent());
		final Optional<AutoTradingSettingResult> autoTrading = findConfigurationUseCase.findAutoTradingSetting()
			.filter(setting -> setting.customerId().equals(customerId));
		final StringBuilder output = new StringBuilder()
			.append("고객: ").append(customer.nickname()).append('\n')
			.append("EMAIL: 등록됨\n\n증권사 인증정보\n");
		BROKERS.forEach(broker -> output.append("- ").append(broker).append(": ")
			.append(status(brokers.get(broker)))
			.append('\n'));
		output.append("\nLLM 설정\n");
		LLM_PROVIDERS.forEach(provider -> output.append("- ").append(provider).append(": ")
			.append(status(llms.get(provider)))
			.append('\n'));
		output.append("\n자동매매 LLM: ").append(autoTrading.map(AutoTradingSettingResult::provider).orElse("미선택"))
			.append("\n등록 계좌: ").append(countAccountUseCase.countBrokerageAccounts()).append("개")
			.append("\n정기 작업\n");
		for (final ScheduledJobType jobType : ScheduledJobType.values()) {
			output.append("- ").append(jobType).append(": ").append(status(customer.scheduledJobs().stream()
				.anyMatch(job -> job.jobType() == jobType && job.enabled()))).append('\n');
		}
		appendCommands(output, customer, brokers, llms, autoTrading);
		return output.toString().stripTrailing();
	}

	private void appendCommands(
		final StringBuilder output,
		final CustomerResult customer,
		final Map<String, Boolean> brokers,
		final Map<String, Boolean> llms,
		final Optional<AutoTradingSettingResult> autoTrading
	) {
		final boolean brokerMissing = !brokers.get(TOSS);
		final boolean llmMissing = llms.containsValue(false);
		final boolean scheduledJobMissing = customer.scheduledJobs().stream()
			.noneMatch(CustomerResult.ScheduledJob::enabled);
		if (!brokerMissing && !llmMissing && autoTrading.isPresent() && !scheduledJobMissing) {
			return;
		}
		output.append("\n등록 명령\n");
		if (brokerMissing) {
			output.append("- 증권사: customer broker-register\n");
		}
		if (llmMissing) {
			output.append("- LLM: customer llm-register\n");
		}
		if (autoTrading.isEmpty()) {
			output.append("- 자동매매 LLM: customer auto-trading-llm\n");
		}
		if (scheduledJobMissing) {
			output.append("- 정기 작업: customer scheduled-job\n");
		}
	}

	private String unconfiguredStatus() {
		return "고객: 미등록\n\n등록 명령\n- 고객: customer register";
	}

	private String status(final boolean registered) {
		return registered ? "등록됨" : "미등록";
	}

	private Map<String, Boolean> registrationStatus(
		final List<String> names,
		final Function<String, Boolean> registered
	) {
		return names.stream().collect(Collectors.toMap(Function.identity(), registered,
			(first, second) -> first, java.util.LinkedHashMap::new));
	}
}
