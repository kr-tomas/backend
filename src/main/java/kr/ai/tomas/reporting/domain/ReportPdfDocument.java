package kr.ai.tomas.reporting.domain;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.Arrays;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.Builder;

/**
 * 이메일 첨부에 사용할 불변 리포트 PDF 문서입니다.
 *
 * @param reportId 리포트 식별자
 * @param fileName PDF 파일명
 * @param contentType PDF Content-Type
 * @param content PDF 파일 내용
 */
@Builder
public record ReportPdfDocument(
	ReportId reportId,
	String fileName,
	String contentType,
	byte[] content
) {
	/** 이메일 첨부가 허용되는 PDF 파일의 최대 크기인 10MiB입니다. */
	public static final int MAX_CONTENT_SIZE_BYTES = 10 * 1024 * 1024;
	/** PDF 파일의 Content-Type입니다. */
	public static final String PDF_CONTENT_TYPE = "application/pdf";

	/** PDF 문서 필수값과 파일 크기를 검증하고 파일 내용을 방어적으로 복사합니다. */
	public ReportPdfDocument {
		if (hasInvalidDocument(reportId, fileName, contentType, content)) {
			throw new ReportingException(REPORT_PDF_INVALID);
		}
		if (content.length > MAX_CONTENT_SIZE_BYTES) {
			throw new ReportingException(REPORT_PDF_SIZE_EXCEEDED);
		}
		content = Arrays.copyOf(content, content.length);
	}

	private static boolean hasInvalidDocument(
		final ReportId reportId,
		final String fileName,
		final String contentType,
		final byte[] content
	) {
		return reportId == null
			|| fileName == null
			|| !fileName.equals(reportId.toPdfFileName())
			|| !PDF_CONTENT_TYPE.equals(contentType)
			|| content == null
			|| content.length == 0;
	}

	/** 외부 변경으로부터 PDF 내용을 보호하도록 복사본을 반환합니다. */
	@Override
	public byte[] content() {
		return Arrays.copyOf(content, content.length);
	}

	/** PDF 파일의 바이트 크기를 반환합니다. */
	public long sizeInBytes() {
		return content.length;
	}
}
