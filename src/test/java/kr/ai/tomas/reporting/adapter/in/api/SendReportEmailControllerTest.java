package kr.ai.tomas.reporting.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.RequestReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.ReportEmailRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class SendReportEmailControllerTest {
	/**
	 * 리포트 이메일 발송을 접수하고 HTTP 202와 요청 정보를 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	void 리포트_이메일_발송을_접수하고_HTTP_202를_반환한다() throws Exception {
		/* given */
		final RequestReportEmailUseCase useCase = mock(RequestReportEmailUseCase.class);
		final String reportId = "20260812-macroeconomic-report";
		final UUID requestId = UUID.fromString("6ff84eb4-e708-4e74-8447-e20e9ec78780");
		when(useCase.requestReportEmail(any(SendReportEmailCommand.class)))
			.thenReturn(new ReportEmailRequestResult(
				requestId, reportId, ReportRequestStatus.ACCEPTED,
				Instant.parse("2026-08-12T03:00:00Z")));
		final String requestBody = """
			{
			  "email": "customer@example.com"
			}
			""";
		log.info("Testing asynchronous report email API. reportId={}", reportId);

		/* when & then */
		MockMvcBuilders.standaloneSetup(new SendReportEmailController(useCase)).build()
			.perform(post("/api/v1/reports/{reportId}/email", reportId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isAccepted())
			.andExpect(jsonPath("$.requestId").value(requestId.toString()))
			.andExpect(jsonPath("$.reportId").value(reportId))
			.andExpect(jsonPath("$.status").value("ACCEPTED"))
			.andExpect(jsonPath("$.requestedAt").value("2026-08-12T03:00:00Z"));
		verify(useCase).requestReportEmail(argThat(command ->
			command.reportId().equals(reportId)
				&& command.recipient().equals("customer@example.com")));
	}

	/** 잘못된 이메일 요청에 HTTP 400을 반환하는지 검증합니다. */
	@Test
	void 이메일_형식이_잘못되면_HTTP_400을_반환한다() throws Exception {
		final RequestReportEmailUseCase useCase = mock(RequestReportEmailUseCase.class);

		MockMvcBuilders.standaloneSetup(new SendReportEmailController(useCase)).build()
			.perform(post("/api/v1/reports/report/email")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"invalid-email\"}"))
			.andExpect(status().isBadRequest());
		verifyNoInteractions(useCase);
	}
}
