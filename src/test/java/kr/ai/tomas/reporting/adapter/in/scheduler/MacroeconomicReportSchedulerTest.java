package kr.ai.tomas.reporting.adapter.in.scheduler;

import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.reporting.config.MacroeconomicReportScheduleProperties;

class MacroeconomicReportSchedulerTest {
	private final CreateMacroeconomicReportUseCase createUseCase = mock(CreateMacroeconomicReportUseCase.class);
	private final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);

	@Test
	void 수신자가_있으면_거시경제_리포트_생성을_요청한다() {
		when(createUseCase.createMacroeconomicReport()).thenReturn(result(ReportRequestStatus.ACCEPTED));
		final var scheduler = scheduler(List.of("customer@example.com"));

		scheduler.createDailyReport();

		verify(createUseCase).createMacroeconomicReport();
		verifyNoInteractions(sendUseCase);
	}

	@Test
	void 기존_리포트가_있으면_설정된_수신자에게_발송한다() {
		when(createUseCase.createMacroeconomicReport()).thenReturn(result(ReportRequestStatus.COMPLETED));
		final var scheduler = scheduler(List.of("first@example.com", "second@example.com"));

		scheduler.createDailyReport();

		verify(sendUseCase, times(2)).sendReportEmail(any());
	}

	@Test
	void 수신자가_없으면_리포트를_생성하지_않는다() {
		scheduler(List.of()).createDailyReport();

		verifyNoInteractions(createUseCase, sendUseCase);
	}

	private MacroeconomicReportScheduler scheduler(final List<String> recipients) {
		return new MacroeconomicReportScheduler(
			createUseCase, sendUseCase, new MacroeconomicReportScheduleProperties(recipients));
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
