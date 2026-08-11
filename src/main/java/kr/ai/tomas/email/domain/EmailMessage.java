package kr.ai.tomas.email.domain;

import static kr.ai.tomas.email.domain.exception.EmailErrorCode.*;

import java.util.List;

import kr.ai.tomas.email.domain.exception.EmailException;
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
		if (recipients == null
			|| recipients.isEmpty()
			|| subject == null
			|| subject.isBlank()
			|| body == null
			|| body.isBlank()
		) {
			throw new EmailException(EMAIL_MESSAGE_INVALID);
		}
		recipients = List.copyOf(recipients);
		attachments = attachments == null ? List.of() : List.copyOf(attachments);
	}
}
