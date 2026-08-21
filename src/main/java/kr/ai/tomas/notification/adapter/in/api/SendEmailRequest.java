package kr.ai.tomas.notification.adapter.in.api;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.notification.domain.email.EmailAttachment;
import kr.ai.tomas.notification.domain.email.EmailMessage;

/**
 * HTTP 이메일 발송 요청입니다.
 *
 * @param recipients 수신 이메일 주소 목록
 * @param subject 이메일 제목
 * @param body 이메일 일반 텍스트 본문
 * @param attachments 첨부파일 목록
 */
public record SendEmailRequest(
	@NotEmpty @Size(max = EmailMessage.MAX_RECIPIENT_COUNT)
	List<@NotBlank @Email @Size(max = EmailAddress.MAX_LENGTH) String> recipients,
	@NotBlank @Size(max = EmailMessage.MAX_SUBJECT_LENGTH) String subject,
	@NotBlank @Size(max = EmailMessage.MAX_BODY_LENGTH) String body,
	List<@Valid EmailAttachmentRequest> attachments
) {
	/**
	 * API 요청을 이메일 발송 명령으로 변환합니다.
	 *
	 * @return 검증된 이메일 도메인을 포함한 발송 명령
	 */
	public SendEmailCommand toCommand() {
		return new SendEmailCommand(EmailMessage.builder()
			.recipients(recipients.stream().map(EmailAddress::new).toList())
			.subject(subject)
			.body(body)
			.attachments(toAttachments())
			.build());
	}

	/** 요청 첨부파일을 이메일 첨부파일 도메인 목록으로 변환합니다. */
	private List<EmailAttachment> toAttachments() {
		return attachments == null
			? List.of()
			: attachments.stream().map(EmailAttachmentRequest::toDomain).toList();
	}

	/**
	 * HTTP 요청에 포함되는 첨부파일입니다.
	 *
	 * @param fileName 첨부파일 이름
	 * @param contentType 첨부파일 MIME Content-Type
	 * @param content Base64로 인코딩되어 전달되는 첨부파일 바이트
	 */
	public record EmailAttachmentRequest(
		@NotBlank @Size(max = EmailAttachment.MAX_FILE_NAME_LENGTH) String fileName,
		@NotBlank String contentType,
		@NotNull @Size(min = 1, max = EmailAttachment.MAX_CONTENT_SIZE_BYTES) byte[] content
	) {
		/** 요청 첨부파일을 검증된 이메일 첨부파일 도메인으로 변환합니다. */
		private EmailAttachment toDomain() {
			return new EmailAttachment(fileName, contentType, content);
		}
	}
}
