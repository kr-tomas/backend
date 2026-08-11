package kr.ai.tomas.reporting.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.reporting.application.port.in.CreatePortfolioReportUseCase;
import kr.ai.tomas.reporting.application.result.PortfolioReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class PortfolioReportControllerTest {
	/** 토스증권 포트폴리오 리포트 API가 HTTP 202와 비동기 접수 정보를 반환하는지 검증합니다. */
	@Test
	void 포트폴리오_리포트_생성을_접수하고_HTTP_202를_반환한다() throws Exception {
		/* given */
		final CreatePortfolioReportUseCase useCase = mock(CreatePortfolioReportUseCase.class);
		when(useCase.createPortfolioReport("TOSS", 2)).thenReturn(PortfolioReportRequestResult.builder()
			.orgEventId("org-event-id")
			.trzEventId("trz-event-id")
			.requestId("org-event-id")
			.brokerCode("TOSS")
			.accountSequence(2)
			.status(ReportRequestStatus.ACCEPTED)
			.requestedAt(Instant.parse("2026-08-10T03:00:00Z"))
			.build());
		log.info("Testing portfolio report API.");

		/* when & then */
		MockMvcBuilders.standaloneSetup(new PortfolioReportController(useCase)).build()
			.perform(post("/api/v1/reporting/portfolio-reports").param("accountSequence", "2"))
			.andExpect(status().isAccepted())
			.andExpect(jsonPath("$.orgEventId").value("org-event-id"))
			.andExpect(jsonPath("$.trzEventId").value("trz-event-id"))
			.andExpect(jsonPath("$.requestId").value("org-event-id"))
			.andExpect(jsonPath("$.brokerCode").value("TOSS"))
			.andExpect(jsonPath("$.accountSequence").value(2))
			.andExpect(jsonPath("$.status").value("ACCEPTED"))
			.andExpect(jsonPath("$.requestedAt").value("2026-08-10T03:00:00Z"));
		verify(useCase).createPortfolioReport("TOSS", 2);
	}
}
