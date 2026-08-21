package kr.ai.tomas.notification.domain.email;

import static kr.ai.tomas.notification.domain.email.exception.EmailErrorCode.*;

import java.util.Arrays;

import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;

import kr.ai.tomas.notification.domain.email.exception.EmailException;

/**
 * 이메일에 포함할 불변 첨부파일입니다.
 *
 * @param fileName 수신자에게 표시할 파일명
 * @param contentType 첨부파일의 MIME Content-Type
 * @param content 첨부파일 바이트
 */
public record EmailAttachment(String fileName, String contentType, byte[] content) {
	/** 첨부파일 이름 최대 길이입니다. */
	public static final int MAX_FILE_NAME_LENGTH = 255;
	/** 첨부파일 한 개에 허용되는 최대 바이트인 10MiB입니다. */
	public static final int MAX_CONTENT_SIZE_BYTES = 10 * 1024 * 1024;

	/**
	 * 첨부파일 필수값을 검증하고 바이트 배열을 방어적으로 복사합니다.
	 *
	 * @param fileName 수신자에게 표시할 파일명
	 * @param contentType 첨부파일의 MIME Content-Type
	 * @param content 첨부파일 바이트
	 * @throws EmailException 첨부파일 정보나 내용이 비어 있는 경우
	 */
	public EmailAttachment {
		if (hasInvalidAttachment(fileName, contentType, content)) {
			throw new EmailException(EMAIL_ATTACHMENT_INVALID);
		}
		if (content.length > MAX_CONTENT_SIZE_BYTES) {
			throw new EmailException(EMAIL_ATTACHMENT_TOO_LARGE);
		}
		fileName = fileName.strip();
		contentType = MediaType.parseMediaType(contentType).toString();
		content = Arrays.copyOf(content, content.length);
	}

	private static boolean hasInvalidAttachment(
		final String fileName,
		final String contentType,
		final byte[] content
	) {
		return invalidFileName(fileName)
			|| invalidContentType(contentType)
			|| content == null
			|| content.length == 0;
	}

	/** 첨부파일 이름이 비어 있거나 경로를 포함하는지 검증합니다. */
	private static boolean invalidFileName(final String fileName) {
		if (fileName == null || fileName.isBlank()) {
			return true;
		}
		final String normalized = fileName.strip();
		return normalized.length() > MAX_FILE_NAME_LENGTH
			|| normalized.equals(".")
			|| normalized.equals("..")
			|| normalized.contains("/")
			|| normalized.contains("\\");
	}

	/** 첨부파일 Content-Type이 구체적인 MIME 타입인지 검증합니다. */
	private static boolean invalidContentType(final String contentType) {
		if (contentType == null || contentType.isBlank()) {
			return true;
		}
		try {
			final MediaType mediaType = MediaType.parseMediaType(contentType);
			return mediaType.isWildcardType() || mediaType.isWildcardSubtype();
		} catch (final InvalidMediaTypeException exception) {
			return true;
		}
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
