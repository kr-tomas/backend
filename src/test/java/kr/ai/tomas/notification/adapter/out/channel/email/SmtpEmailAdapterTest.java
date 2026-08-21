package kr.ai.tomas.notification.adapter.out.channel.email;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.javamail.JavaMailSender;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import kr.ai.tomas.notification.adapter.out.channel.email.config.EmailProperties;
import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.notification.domain.email.EmailAttachment;
import kr.ai.tomas.notification.domain.email.EmailMessage;
import kr.ai.tomas.notification.domain.email.exception.EmailException;

class SmtpEmailAdapterTest {
	private static final Instant NOW = Instant.parse("2026-08-12T00:00:00Z");
	private final JavaMailSender mailSender = mock(JavaMailSender.class);
	private final EmailProperties properties = new EmailProperties(
		"localhost", 1025, "", "", "noreply@tomas.local", "TOMAS", false, false,
		5000, 5000, 5000);
	private final SmtpEmailAdapter adapter = new SmtpEmailAdapter(
		mailSender, properties, Clock.fixed(NOW, ZoneOffset.UTC));

	@Test
	void 수신자와_PDF_첨부파일을_MIME_메시지로_전송한다() throws Exception {
		final MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
		when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("계좌 리포트")
			.body("리포트를 전달합니다.")
			.attachments(List.of(new EmailAttachment("report.pdf", "application/pdf", new byte[] {1, 2, 3})))
			.build();

		final var result = adapter.send(message);

		verify(mailSender).send(mimeMessage);
		assertThat(result.deliveryId()).isNotNull();
		assertThat(result.sentAt()).isEqualTo(NOW);
		assertThat(mimeMessage.getAllRecipients()).extracting(Object::toString)
			.containsExactly("user@example.com");
		assertThat(mimeMessage.getSubject()).isEqualTo("계좌 리포트");
	}

	@Test
	void SMTP_전송에_실패하면_EmailException으로_변환한다() {
		when(mailSender.createMimeMessage()).thenThrow(new MailSendException("SMTP 실패"));
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("리포트")
			.body("본문")
			.build();

		assertThatThrownBy(() -> adapter.send(message))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00004")
			.hasCauseInstanceOf(MailSendException.class);
	}

	@Test
	void SMTP_연결에_실패하면_연결_에러코드로_변환한다() {
		when(mailSender.createMimeMessage()).thenThrow(
			new MailSendException("SMTP 연결 실패", new ConnectException("Connection refused")));
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("리포트")
			.body("본문")
			.build();

		assertThatThrownBy(() -> adapter.send(message))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00012")
			.hasCauseInstanceOf(MailSendException.class);
	}

	@Test
	void SMTP_타임아웃은_연결_에러코드로_변환한다() {
		when(mailSender.createMimeMessage()).thenThrow(
			new MailSendException("SMTP 응답 지연", new SocketTimeoutException("Read timed out")));
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("리포트")
			.body("본문")
			.build();

		assertThatThrownBy(() -> adapter.send(message))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00012");
	}

	@Test
	void SMTP_인증에_실패하면_인증_에러코드로_변환한다() {
		when(mailSender.createMimeMessage()).thenThrow(new MailAuthenticationException("인증 실패"));
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("리포트")
			.body("본문")
			.build();

		assertThatThrownBy(() -> adapter.send(message))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00011");
	}

	@Test
	void MIME_메시지_구성에_실패하면_발송_에러코드로_변환한다() throws Exception {
		final MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties())) {
			/** 테스트를 위해 제목 구성 실패를 발생시킵니다. */
			@Override
			public void setSubject(final String subject, final String charset)
				throws jakarta.mail.MessagingException {
				throw new jakarta.mail.MessagingException("MIME 구성 실패");
			}
		};
		when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("리포트")
			.body("본문")
			.build();

		assertThatThrownBy(() -> adapter.send(message))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00004");
	}
}
