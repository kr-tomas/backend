package kr.ai.tomas.reporting.adapter.in.scheduler;

import org.springframework.scheduling.annotation.Scheduled;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.reporting.config.MacroeconomicReportScheduleProperties;
import lombok.RequiredArgsConstructor;

/** 설정된 시각에 거시경제 리포트 생성을 요청하는 스케줄러입니다. */
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class MacroeconomicReportScheduler {
	private final CreateMacroeconomicReportUseCase createMacroeconomicReportUseCase;
	private final SendReportEmailUseCase sendReportEmailUseCase;
	private final MacroeconomicReportScheduleProperties properties;

	/** 수신자가 설정된 경우 기존 비동기 리포트 생성 흐름을 시작합니다. */
	@Scheduled(cron = "${reporting.macroeconomic.schedule.cron}", zone = "${reporting.macroeconomic.schedule.zone}")
	public void createDailyReport() {
		if (properties.recipients().isEmpty()) {
			return;
		}
		final var result = createMacroeconomicReportUseCase.createMacroeconomicReport();
		if (result.status() == ReportRequestStatus.COMPLETED) {
			for (String recipient : properties.recipients()) {
				sendReportEmailUseCase.sendReportEmail(new SendReportEmailCommand(result.reportId(), recipient));
			}
		}
	}
}
