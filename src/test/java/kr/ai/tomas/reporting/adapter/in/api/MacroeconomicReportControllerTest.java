package kr.ai.tomas.reporting.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MacroeconomicReportControllerTest {
	/** 거시경제 리포트 API가 비동기 접수 정보와 HTTP 202를 반환하는지 검증합니다. */
	@Test
	void 거시경제_PDF_리포트_생성을_접수하고_HTTP_202를_반환한다() throws Exception {
		/* given */
		final CreateMacroeconomicReportUseCase useCase = mock(CreateMacroeconomicReportUseCase.class);
		final String reportId = "20260810-macroeconomic-report";
		when(useCase.createMacroeconomicReport()).thenReturn(MacroeconomicReportRequestResult.builder()
			.orgEventId("original-event-id")
			.trzEventId("transaction-id")
			.reportId(reportId)
			.status(ReportRequestStatus.ACCEPTED)
			.requestedAt(Instant.parse("2026-08-10T03:00:00Z"))
			.build());
		log.info("Testing macroeconomic report API. reportId={}", reportId);

		/* when & then */
		MockMvcBuilders.standaloneSetup(new MacroeconomicReportController(useCase)).build()
			.perform(post("/api/v1/reporting/macroeconomic-reports"))
			.andExpect(status().isAccepted())
			.andExpect(jsonPath("$.orgEventId").value("original-event-id"))
			.andExpect(jsonPath("$.trzEventId").value("transaction-id"))
			.andExpect(jsonPath("$.reportId").value(reportId))
			.andExpect(jsonPath("$.status").value("ACCEPTED"))
			.andExpect(jsonPath("$.requestedAt").value("2026-08-10T03:00:00Z"));
		verify(useCase).createMacroeconomicReport();
		log.info("Macroeconomic report API response verified. status={}", 202);
	}
}
