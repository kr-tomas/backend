package kr.ai.tomas.reporting.application.result;

import java.util.Arrays;

import kr.ai.tomas.reporting.domain.ReportPdfDocument;
import lombok.Builder;

/**
 * 조회한 리포트 PDF 결과입니다.
 *
 * @param reportId 리포트 식별자
 * @param fileName PDF 파일명
 * @param contentType PDF Content-Type
 * @param content PDF 파일 내용
 */
@Builder
public record ReportPdfResult(
	String reportId,
	String fileName,
	String contentType,
	byte[] content
) {
	/** 결과가 보유한 PDF 내용이 변경되지 않도록 방어적으로 복사합니다. */
	public ReportPdfResult {
		content = Arrays.copyOf(content, content.length);
	}

	/** 도메인 PDF 문서를 Application Result로 변환합니다. */
	public static ReportPdfResult from(final ReportPdfDocument document) {
		return ReportPdfResult.builder()
			.reportId(document.reportId().value())
			.fileName(document.fileName())
			.contentType(document.contentType())
			.content(document.content())
			.build();
	}

	/** 외부 변경으로부터 PDF 내용을 보호하도록 복사본을 반환합니다. */
	@Override
	public byte[] content() {
		return Arrays.copyOf(content, content.length);
	}
}
