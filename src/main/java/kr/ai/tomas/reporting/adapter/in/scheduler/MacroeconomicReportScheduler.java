package kr.ai.tomas.reporting.adapter.in.scheduler;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.customer.application.port.in.FindScheduledJobRecipientsUseCase;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;
import lombok.RequiredArgsConstructor;

/** 설정된 시각에 거시경제 리포트 생성을 요청하는 스케줄러입니다. */
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class MacroeconomicReportScheduler {
	private final CreateMacroeconomicReportUseCase createMacroeconomicReportUseCase;
	private final SendReportEmailUseCase sendReportEmailUseCase;
	private final FindMarketScheduleUseCase findMarketScheduleUseCase;
	private final FindScheduledJobRecipientsUseCase findRecipientsUseCase;

	/** 발송을 신청한 고객이 있는 경우 기존 비동기 리포트 생성 흐름을 시작합니다. */
	@Scheduled(cron = "${reporting.macroeconomic.schedule.cron}", zone = "${reporting.macroeconomic.schedule.zone}")
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public void createDailyReport() {
		final List<ScheduledJobRecipientResult> recipients = findRecipientsUseCase.findMacroeconomicReportRecipients();
		if (recipients.isEmpty() || hasNoBusinessMarket()) {
			return;
		}
		final MacroeconomicReportRequestResult result = createMacroeconomicReportUseCase.createMacroeconomicReport();
		if (result.status() == ReportRequestStatus.COMPLETED) {
			for (ScheduledJobRecipientResult recipient : recipients) {
				sendReportEmailUseCase.sendReportEmail(SendReportEmailCommand.builder()
					.reportId(result.reportId())
					.recipient(recipient.emailAddress())
					.build());
			}
		}
	}

	/** 한국장과 미국장이 모두 휴장인지 확인합니다. */
	private boolean hasNoBusinessMarket() {
		return findMarketScheduleUseCase.findMarketSchedules(null).stream()
			.noneMatch(MarketScheduleResult::businessDay);
	}
}
