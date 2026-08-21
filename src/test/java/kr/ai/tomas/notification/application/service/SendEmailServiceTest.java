package kr.ai.tomas.notification.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.application.port.out.SendEmailPort;
import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import kr.ai.tomas.notification.domain.email.EmailMessage;

class SendEmailServiceTest {
	@Test
	void 이메일_메시지를_Out_Port에_전달한다() {
		final SendEmailPort port = mock(SendEmailPort.class);
		final SendEmailService service = new SendEmailService(port);
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("리포트")
			.body("리포트를 전달합니다.")
			.build();
		final EmailDeliveryResult expected = new EmailDeliveryResult(
			UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), Instant.parse("2026-08-12T00:00:00Z"));
		when(port.send(message)).thenReturn(expected);

		assertThat(service.send(new SendEmailCommand(message))).isEqualTo(expected);
		verify(port).send(message);
	}
}
