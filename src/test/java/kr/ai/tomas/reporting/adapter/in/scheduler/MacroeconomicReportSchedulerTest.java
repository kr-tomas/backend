package kr.ai.tomas.reporting.adapter.in.scheduler;

import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindScheduledJobRecipientsUseCase;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;

class MacroeconomicReportSchedulerTest {
	private final CreateMacroeconomicReportUseCase createUseCase = mock(CreateMacroeconomicReportUseCase.class);
	private final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);
	private final FindMarketScheduleUseCase findMarketScheduleUseCase = mock(FindMarketScheduleUseCase.class);
	private final FindScheduledJobRecipientsUseCase findRecipientsUseCase =
		mock(FindScheduledJobRecipientsUseCase.class);

	@Test
	void 수신자가_있으면_거시경제_리포트_생성을_요청한다() {
		when(findRecipientsUseCase.findMacroeconomicReportRecipients()).thenReturn(recipients("customer@example.com"));
		when(findMarketScheduleUseCase.findMarketSchedules(null)).thenReturn(List.of(market("KR", true), market("US", false)));
		when(createUseCase.createMacroeconomicReport()).thenReturn(result(ReportRequestStatus.ACCEPTED));

		scheduler().createDailyReport();

		verify(createUseCase).createMacroeconomicReport();
		verifyNoInteractions(sendUseCase);
	}

	@Test
	void 기존_리포트가_있으면_설정된_수신자에게_발송한다() {
		when(findRecipientsUseCase.findMacroeconomicReportRecipients())
			.thenReturn(recipients("first@example.com", "second@example.com"));
		when(findMarketScheduleUseCase.findMarketSchedules(null)).thenReturn(List.of(market("KR", false), market("US", true)));
		when(createUseCase.createMacroeconomicReport()).thenReturn(result(ReportRequestStatus.COMPLETED));

		scheduler().createDailyReport();

		verify(sendUseCase, times(2)).sendReportEmail(any());
	}

	@Test
	void 수신자가_없으면_리포트를_생성하지_않는다() {
		when(findRecipientsUseCase.findMacroeconomicReportRecipients()).thenReturn(List.of());

		scheduler().createDailyReport();

		verifyNoInteractions(createUseCase, sendUseCase, findMarketScheduleUseCase);
	}

	@Test
	void 한국장과_미국장이_모두_휴장이면_리포트를_생성하지_않는다() {
		when(findRecipientsUseCase.findMacroeconomicReportRecipients()).thenReturn(recipients("customer@example.com"));
		when(findMarketScheduleUseCase.findMarketSchedules(null)).thenReturn(List.of(market("KR", false), market("US", false)));

		scheduler().createDailyReport();

		verify(findMarketScheduleUseCase).findMarketSchedules(null);
		verifyNoInteractions(createUseCase, sendUseCase);
	}

	private MacroeconomicReportScheduler scheduler() {
		return new MacroeconomicReportScheduler(
			createUseCase, sendUseCase, findMarketScheduleUseCase, findRecipientsUseCase);
	}

	private List<ScheduledJobRecipientResult> recipients(final String... emails) {
		return java.util.Arrays.stream(emails)
			.map(email -> ScheduledJobRecipientResult.builder()
				.customerId(ObjectId.of("CUST-CSTM-20260813000000-aaaaaaaaaaa"))
				.emailAddress(email)
				.build())
			.toList();
	}

	private MarketScheduleResult market(final String marketCode, final boolean businessDay) {
		return new MarketScheduleResult(marketCode, marketCode, "UTC", LocalDate.of(2026, 8, 15), businessDay,
			businessDay ? "CLOSED" : "HOLIDAY", false, null, null, null);
	}

	private MacroeconomicReportRequestResult result(final ReportRequestStatus status) {
		return MacroeconomicReportRequestResult.builder()
			.orgEventId("org")
			.trzEventId("trz")
			.reportId("20260815-macroeconomic-report")
			.status(status)
			.requestedAt(Instant.parse("2026-08-15T00:00:00Z"))
			.build();
	}
}
