package kr.ai.tomas.reporting.adapter.in.scheduler;

import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.reporting.config.MacroeconomicReportScheduleProperties;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;

class MacroeconomicReportSchedulerTest {
	private final CreateMacroeconomicReportUseCase createUseCase = mock(CreateMacroeconomicReportUseCase.class);
	private final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);
	private final FindMarketScheduleUseCase findMarketScheduleUseCase = mock(FindMarketScheduleUseCase.class);

	@Test
	void 수신자가_있으면_거시경제_리포트_생성을_요청한다() {
		when(findMarketScheduleUseCase.findMarketSchedules(null)).thenReturn(List.of(market("KR", true), market("US", false)));
		when(createUseCase.createMacroeconomicReport()).thenReturn(result(ReportRequestStatus.ACCEPTED));
		final var scheduler = scheduler(List.of("customer@example.com"));

		scheduler.createDailyReport();

		verify(createUseCase).createMacroeconomicReport();
		verifyNoInteractions(sendUseCase);
	}

	@Test
	void 기존_리포트가_있으면_설정된_수신자에게_발송한다() {
		when(findMarketScheduleUseCase.findMarketSchedules(null)).thenReturn(List.of(market("KR", false), market("US", true)));
		when(createUseCase.createMacroeconomicReport()).thenReturn(result(ReportRequestStatus.COMPLETED));
		final var scheduler = scheduler(List.of("first@example.com", "second@example.com"));

		scheduler.createDailyReport();

		verify(sendUseCase, times(2)).sendReportEmail(any());
	}

	@Test
	void 수신자가_없으면_리포트를_생성하지_않는다() {
		scheduler(List.of()).createDailyReport();

		verifyNoInteractions(createUseCase, sendUseCase, findMarketScheduleUseCase);
	}

	@Test
	void 한국장과_미국장이_모두_휴장이면_리포트를_생성하지_않는다() {
		when(findMarketScheduleUseCase.findMarketSchedules(null)).thenReturn(List.of(market("KR", false), market("US", false)));

		scheduler(List.of("customer@example.com")).createDailyReport();

		verify(findMarketScheduleUseCase).findMarketSchedules(null);
		verifyNoInteractions(createUseCase, sendUseCase);
	}

	private MacroeconomicReportScheduler scheduler(final List<String> recipients) {
		return new MacroeconomicReportScheduler(
			createUseCase, sendUseCase, findMarketScheduleUseCase,
			new MacroeconomicReportScheduleProperties(recipients));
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
