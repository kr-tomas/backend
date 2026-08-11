package kr.ai.tomas.email.domain;

import static kr.ai.tomas.email.domain.exception.EmailErrorCode.*;

import java.util.Arrays;

import kr.ai.tomas.email.domain.exception.EmailException;

/**
 * 이메일에 포함할 불변 첨부파일입니다.
 *
 * @param fileName 수신자에게 표시할 파일명
 * @param contentType 첨부파일의 MIME Content-Type
 * @param content 첨부파일 바이트
 */
public record EmailAttachment(String fileName, String contentType, byte[] content) {
	/**
	 * 첨부파일 필수값을 검증하고 바이트 배열을 방어적으로 복사합니다.
	 *
	 * @param fileName 수신자에게 표시할 파일명
	 * @param contentType 첨부파일의 MIME Content-Type
	 * @param content 첨부파일 바이트
	 * @throws EmailException 첨부파일 정보나 내용이 비어 있는 경우
	 */
	public EmailAttachment {
		if (fileName == null
			|| fileName.isBlank()
			|| contentType == null
			|| contentType.isBlank()
			|| content == null
			|| content.length == 0
		) {
			throw new EmailException(EMAIL_ATTACHMENT_INVALID);
		}
		content = Arrays.copyOf(content, content.length);
	}

	/**
	 * 내부 첨부파일 데이터가 변경되지 않도록 복사본을 반환합니다.
	 *
	 * @return 첨부파일 바이트 복사본
	 */
	@Override
	public byte[] content() {
		return Arrays.copyOf(content, content.length);
	}
}
