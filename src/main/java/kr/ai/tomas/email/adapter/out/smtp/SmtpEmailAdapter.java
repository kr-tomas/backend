package kr.ai.tomas.email.adapter.out.smtp;

import static kr.ai.tomas.email.domain.exception.EmailErrorCode.*;

import java.io.UnsupportedEncodingException;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.email.adapter.out.smtp.config.EmailProperties;
import kr.ai.tomas.email.application.port.out.SendEmailPort;
import kr.ai.tomas.email.domain.EmailAttachment;
import kr.ai.tomas.email.domain.EmailDeliveryResult;
import kr.ai.tomas.email.domain.EmailMessage;
import kr.ai.tomas.email.domain.exception.EmailException;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class SmtpEmailAdapter implements SendEmailPort {
	private static final String CHARACTER_ENCODING = "UTF-8";

	private final JavaMailSender mailSender;
	private final EmailProperties properties;
	private final Clock clock;

	@Override
	public EmailDeliveryResult send(final EmailMessage message) {
		try {
			mailSender.send(toMimeMessage(message));
			return EmailDeliveryResult.builder()
				.deliveryId(UUID.randomUUID())
				.sentAt(Instant.now(clock))
				.build();
		} catch (final MessagingException | UnsupportedEncodingException | MailException exception) {
			throw new EmailException(EMAIL_SEND_FAILED, exception);
		}
	}

	private MimeMessage toMimeMessage(final EmailMessage message)
		throws MessagingException, UnsupportedEncodingException {
		final MimeMessage mimeMessage = mailSender.createMimeMessage();
		final MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, CHARACTER_ENCODING);
		helper.setFrom(properties.senderAddress(), properties.senderName());
		helper.setTo(message.recipients().stream().map(recipient -> recipient.value()).toArray(String[]::new));
		helper.setSubject(message.subject());
		helper.setText(message.body(), false);
		for (EmailAttachment attachment : message.attachments()) {
			helper.addAttachment(attachment.fileName(), new ByteArrayResource(attachment.content()),
				attachment.contentType());
		}
		return mimeMessage;
	}
}
