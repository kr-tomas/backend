package kr.ai.tomas.reporting.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MacroeconomicReportControllerTest {
	/** 거시경제 리포트 API가 생성된 PDF 정보와 HTTP 201을 반환하는지 검증합니다. */
	@Test
	void 거시경제_PDF_리포트를_생성하고_HTTP_201을_반환한다() throws Exception {
		/* given */
		final CreateMacroeconomicReportUseCase useCase = mock(CreateMacroeconomicReportUseCase.class);
		final String reportId = UUID.randomUUID().toString();
		when(useCase.createMacroeconomicReport()).thenReturn(new MacroeconomicReportResult(
			"original-event-id", "transaction-id", reportId, "macro.md", "macro.pdf", 8192L,
			Instant.parse("2026-08-10T03:00:00Z")));
		log.info("Testing macroeconomic report API. reportId={}", reportId);

		/* when & then */
		MockMvcBuilders.standaloneSetup(new MacroeconomicReportController(useCase)).build()
			.perform(post("/api/v1/reporting/macroeconomic-reports"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.orgEventId").value("original-event-id"))
			.andExpect(jsonPath("$.trzEventId").value("transaction-id"))
			.andExpect(jsonPath("$.reportId").value(reportId.toString()))
			.andExpect(jsonPath("$.markdownFileName").value("macro.md"))
			.andExpect(jsonPath("$.pdfFileName").value("macro.pdf"))
			.andExpect(jsonPath("$.pdfSizeInBytes").value(8192));
		verify(useCase).createMacroeconomicReport();
		log.info("Macroeconomic report API response verified. status={}", 201);
	}
}
