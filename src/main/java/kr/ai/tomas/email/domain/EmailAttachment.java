package kr.ai.tomas.email.domain;

import static kr.ai.tomas.email.domain.exception.EmailErrorCode.*;

import java.util.Arrays;

import kr.ai.tomas.email.domain.exception.EmailException;

public record EmailAttachment(String fileName, String contentType, byte[] content) {
	public EmailAttachment {
		if (fileName == null || fileName.isBlank() || contentType == null || contentType.isBlank()
			|| content == null || content.length == 0) {
			throw new EmailException(EMAIL_ATTACHMENT_INVALID);
		}
		content = Arrays.copyOf(content, content.length);
	}

	@Override
	public byte[] content() {
		return Arrays.copyOf(content, content.length);
	}
}
