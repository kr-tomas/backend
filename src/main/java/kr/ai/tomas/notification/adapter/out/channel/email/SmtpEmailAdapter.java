package kr.ai.tomas.notification.adapter.out.channel.email;

import static kr.ai.tomas.notification.domain.email.exception.EmailErrorCode.*;

import java.io.UnsupportedEncodingException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.notification.adapter.out.channel.email.config.EmailProperties;
import kr.ai.tomas.notification.application.port.out.SendEmailPort;
import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.notification.domain.email.EmailAttachment;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import kr.ai.tomas.notification.domain.email.EmailMessage;
import kr.ai.tomas.notification.domain.email.exception.EmailException;
import lombok.RequiredArgsConstructor;

/** 이메일 도메인 메시지를 MIME 메시지로 변환하여 SMTP 서버로 전송하는 Out Adapter입니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class SmtpEmailAdapter implements SendEmailPort {
	private static final String CHARACTER_ENCODING = "UTF-8";

	private final JavaMailSender mailSender;
	private final EmailProperties properties;
	private final Clock clock;

	/**
	 * 이메일 메시지를 SMTP로 전송하고 발송 식별자와 완료 시각을 반환합니다.
	 *
	 * @param message 수신자, 제목, 본문과 첨부파일을 포함한 이메일 메시지
	 * @return 이메일 발송 결과
	 * @throws EmailException MIME 메시지를 구성하지 못하거나 SMTP 전송에 실패한 경우
	 */
	@Override
	public EmailDeliveryResult send(final EmailMessage message) {
		try {
			mailSender.send(toMimeMessage(message));
			return EmailDeliveryResult.builder()
				.deliveryId(UUID.randomUUID())
				.sentAt(Instant.now(clock))
				.build();
		} catch (final MailAuthenticationException exception) {
			throw new EmailException(EMAIL_SMTP_AUTHENTICATION_FAILED, exception);
		} catch (final MailException exception) {
			if (hasCause(exception, ConnectException.class)
				|| hasCause(exception, SocketTimeoutException.class)
			) {
				throw new EmailException(EMAIL_SMTP_CONNECTION_FAILED, exception);
			}
			throw new EmailException(EMAIL_SEND_FAILED, exception);
		} catch (final MessagingException | UnsupportedEncodingException exception) {
			throw new EmailException(EMAIL_SEND_FAILED, exception);
		}
	}

	/** 예외 원인 체인에 지정한 통신 예외가 있는지 확인합니다. */
	private boolean hasCause(final Throwable throwable, final Class<? extends Throwable> causeType) {
		Throwable current = throwable;
		while (current != null) {
			if (causeType.isInstance(current)) {
				return true;
			}
			current = current.getCause();
		}
		return false;
	}

	/**
	 * 이메일 도메인 메시지를 Java Mail에서 전송할 MIME 메시지로 변환합니다.
	 *
	 * @param message 변환할 이메일 메시지
	 * @return 발신자, 수신자, 본문과 첨부파일이 설정된 MIME 메시지
	 * @throws MessagingException MIME 필드 또는 첨부파일을 구성하지 못한 경우
	 * @throws UnsupportedEncodingException 발신자 이름의 문자 인코딩을 지원하지 않는 경우
	 */
	private MimeMessage toMimeMessage(final EmailMessage message)
		throws MessagingException, UnsupportedEncodingException {
		final MimeMessage mimeMessage = mailSender.createMimeMessage();
		final MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, CHARACTER_ENCODING);
		helper.setFrom(properties.senderAddress(), properties.senderName());
		helper.setTo(message.recipients().stream().map(EmailAddress::value).toArray(String[]::new));
		helper.setSubject(message.subject());
		helper.setText(message.body(), false);
		for (EmailAttachment attachment : message.attachments()) {
			helper.addAttachment(attachment.fileName(), new ByteArrayResource(attachment.content()),
				attachment.contentType());
		}
		return mimeMessage;
	}
}
