package kr.ai.tomas.email.adapter.in.api;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.email.application.command.SendEmailCommand;
import kr.ai.tomas.email.application.port.in.SendEmailUseCase;
import kr.ai.tomas.email.domain.EmailDeliveryResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class SendEmailControllerTest {
	/**
	 * 이메일 발송 요청을 UseCase로 전달하고 HTTP 201과 발송 결과를 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	void 이메일을_발송하고_HTTP_201을_반환한다() throws Exception {
		/* given */
		final SendEmailUseCase useCase = mock(SendEmailUseCase.class);
		final UUID deliveryId = UUID.fromString("d105d25b-9fa0-4717-84f8-08a102056710");
		final Instant sentAt = Instant.parse("2026-08-12T03:00:00Z");
		when(useCase.send(any(SendEmailCommand.class)))
			.thenReturn(new EmailDeliveryResult(deliveryId, sentAt));
		final String requestBody = """
			{
			  "recipients": ["customer@example.com", "manager@example.com"],
			  "subject": "TOMAS 리포트",
			  "body": "요청하신 리포트를 전달합니다.",
			  "attachments": [{
			    "fileName": "report.pdf",
			    "contentType": "application/pdf",
			    "content": "AQID"
			  }]
			}
			""";
		log.info("Testing email send API. recipientCount={}, attachmentCount={}", 2, 1);

		/* when & then */
		MockMvcBuilders.standaloneSetup(new SendEmailController(useCase)).build()
			.perform(post("/api/v1/emails")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.deliveryId").value(deliveryId.toString()))
			.andExpect(jsonPath("$.sentAt").value("2026-08-12T03:00:00Z"));
		verify(useCase).send(argThat(command -> validCommand(command)));
		log.info("Email send API response verified. status={}, deliveryId={}", 201, deliveryId);
	}

	/** 수신자가 없는 요청에 HTTP 400을 반환하고 UseCase를 호출하지 않는지 검증합니다. */
	@Test
	void 수신자가_없으면_HTTP_400을_반환한다() throws Exception {
		/* given */
		final SendEmailUseCase useCase = mock(SendEmailUseCase.class);
		final String requestBody = """
			{
			  "recipients": [],
			  "subject": "TOMAS 리포트",
			  "body": "요청하신 리포트를 전달합니다."
			}
			""";
		log.info("Testing invalid email send API. recipientCount={}", 0);

		/* when & then */
		MockMvcBuilders.standaloneSetup(new SendEmailController(useCase)).build()
			.perform(post("/api/v1/emails")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isBadRequest());
		verifyNoInteractions(useCase);
	}

	/** 이메일 발송 명령에 HTTP 요청의 모든 값이 변환되었는지 확인합니다. */
	private boolean validCommand(final SendEmailCommand command) {
		assertThat(command.message().recipients())
			.extracting(recipient -> recipient.value())
			.containsExactly("customer@example.com", "manager@example.com");
		assertThat(command.message().subject()).isEqualTo("TOMAS 리포트");
		assertThat(command.message().body()).isEqualTo("요청하신 리포트를 전달합니다.");
		assertThat(command.message().attachments()).singleElement().satisfies(attachment -> {
			assertThat(attachment.fileName()).isEqualTo("report.pdf");
			assertThat(attachment.contentType()).isEqualTo("application/pdf");
			assertThat(attachment.content()).containsExactly(1, 2, 3);
		});
		return true;
	}
}
