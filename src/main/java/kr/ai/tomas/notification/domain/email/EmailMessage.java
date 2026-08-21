package kr.ai.tomas.notification.domain.email;

import static kr.ai.tomas.notification.domain.email.exception.EmailErrorCode.*;

import java.util.List;
import java.util.Objects;

import kr.ai.tomas.notification.domain.email.exception.EmailException;
import lombok.Builder;

/**
 * 공급자 기술과 독립적인 이메일 발송 메시지입니다.
 *
 * @param recipients 수신 이메일 주소 목록
 * @param subject 이메일 제목
 * @param body 이메일 일반 텍스트 본문
 * @param attachments 첨부파일 목록
 */
@Builder
public record EmailMessage(
	List<EmailAddress> recipients,
	String subject,
	String body,
	List<EmailAttachment> attachments
) {
	/** 한 메시지에서 허용하는 최대 수신자 수입니다. */
	public static final int MAX_RECIPIENT_COUNT = 1;
	/** 이메일 제목 최대 길이입니다. */
	public static final int MAX_SUBJECT_LENGTH = 200;
	/** 이메일 본문 최대 길이입니다. */
	public static final int MAX_BODY_LENGTH = 100_000;

	/**
	 * 메시지 필수값을 검증하고 수신자와 첨부파일 목록을 불변 목록으로 복사합니다.
	 *
	 * @param recipients 수신 이메일 주소 목록
	 * @param subject 이메일 제목
	 * @param body 이메일 일반 텍스트 본문
	 * @param attachments 첨부파일 목록
	 * @throws EmailException 수신자, 제목 또는 본문이 비어 있는 경우
	 */
	public EmailMessage {
		if (hasInvalidMessage(recipients, subject, body)) {
			throw new EmailException(EMAIL_MESSAGE_INVALID);
		}
		if (attachments != null && attachments.stream().anyMatch(Objects::isNull)) {
			throw new EmailException(EMAIL_ATTACHMENT_INVALID);
		}
		recipients = recipients.stream().distinct().toList();
		if (recipients.size() > MAX_RECIPIENT_COUNT) {
			throw new EmailException(EMAIL_RECIPIENT_LIMIT_EXCEEDED);
		}
		if (subject.strip().length() > MAX_SUBJECT_LENGTH) {
			throw new EmailException(EMAIL_SUBJECT_TOO_LONG);
		}
		if (body.length() > MAX_BODY_LENGTH) {
			throw new EmailException(EMAIL_BODY_TOO_LONG);
		}
		subject = subject.strip();
		attachments = attachments == null ? List.of() : List.copyOf(attachments);
	}

	private static boolean hasInvalidMessage(
		final List<EmailAddress> recipients,
		final String subject,
		final String body
	) {
		return hasInvalidRecipients(recipients)
			|| subject == null
			|| subject.isBlank()
			|| body == null
			|| body.isBlank();
	}

	private static boolean hasInvalidRecipients(final List<EmailAddress> recipients) {
		return recipients == null || recipients.isEmpty() || recipients.stream().anyMatch(Objects::isNull);
	}
}
