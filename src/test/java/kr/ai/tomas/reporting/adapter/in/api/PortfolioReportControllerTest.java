package kr.ai.tomas.reporting.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.reporting.application.port.in.CreatePortfolioReportUseCase;
import kr.ai.tomas.reporting.application.result.PortfolioReportResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class PortfolioReportControllerTest {
	/** 토스증권 포트폴리오 리포트 API가 HTTP 201과 생성 파일 정보를 반환하는지 검증합니다. */
	@Test
	void 포트폴리오_리포트를_생성하고_HTTP_201을_반환한다() throws Exception {
		/* given */
		final CreatePortfolioReportUseCase useCase = mock(CreatePortfolioReportUseCase.class);
		when(useCase.createPortfolioReport("TOSS", 2)).thenReturn(PortfolioReportResult.builder()
			.orgEventId("org-event-id").trzEventId("trz-event-id").reportId("portfolio-report")
			.markdownFileName("portfolio.md").pdfFileName("portfolio.pdf").pdfSizeInBytes(4096L)
			.createdAt(Instant.parse("2026-08-10T03:00:00Z")).build());
		log.info("Testing portfolio report API.");

		/* when & then */
		MockMvcBuilders.standaloneSetup(new PortfolioReportController(useCase)).build()
			.perform(post("/api/v1/reporting/portfolio-reports").param("accountSequence", "2"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.orgEventId").value("org-event-id"))
			.andExpect(jsonPath("$.trzEventId").value("trz-event-id"))
			.andExpect(jsonPath("$.reportId").value("portfolio-report"))
			.andExpect(jsonPath("$.markdownFileName").value("portfolio.md"))
			.andExpect(jsonPath("$.pdfFileName").value("portfolio.pdf"))
			.andExpect(jsonPath("$.pdfSizeInBytes").value(4096))
			.andExpect(jsonPath("$.createdAt").value("2026-08-10T03:00:00Z"));
		verify(useCase).createPortfolioReport("TOSS", 2);
	}
}
