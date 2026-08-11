package kr.ai.tomas.email.domain;

import static kr.ai.tomas.email.domain.exception.EmailErrorCode.*;

import java.util.List;

import kr.ai.tomas.email.domain.exception.EmailException;
import lombok.Builder;

@Builder
public record EmailMessage(
	List<EmailAddress> recipients,
	String subject,
	String body,
	List<EmailAttachment> attachments
) {
	public EmailMessage {
		if (recipients == null || recipients.isEmpty() || subject == null || subject.isBlank()
			|| body == null || body.isBlank()) {
			throw new EmailException(EMAIL_MESSAGE_INVALID);
		}
		recipients = List.copyOf(recipients);
		attachments = attachments == null ? List.of() : List.copyOf(attachments);
	}
}
