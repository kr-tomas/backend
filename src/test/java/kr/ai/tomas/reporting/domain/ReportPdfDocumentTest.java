package kr.ai.tomas.reporting.domain;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

class ReportPdfDocumentTest {
	/** PDF 내용이 외부 배열 변경으로부터 보호되고 파일 크기를 반환하는지 검증합니다. */
	@Test
	void PDF_내용을_방어적으로_복사한다() {
		final byte[] content = {1, 2, 3};
		final ReportPdfDocument document = document(content);

		content[0] = 9;
		final byte[] returned = document.content();
		returned[1] = 9;

		assertThat(document.content()).containsExactly(1, 2, 3);
		assertThat(document.sizeInBytes()).isEqualTo(3);
	}

	/** PDF 필수 정보가 올바르지 않으면 예외가 발생하는지 검증합니다. */
	@Test
	void PDF_필수_정보가_올바르지_않으면_예외가_발생한다() {
		final ReportId reportId = new ReportId("report");
		assertThatThrownBy(() -> new ReportPdfDocument(
			null, "report.pdf", ReportPdfDocument.PDF_CONTENT_TYPE, new byte[] {1}))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00028");
		assertThatThrownBy(() -> new ReportPdfDocument(
			reportId, "other.pdf", ReportPdfDocument.PDF_CONTENT_TYPE, new byte[] {1}))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00028");
		assertThatThrownBy(() -> new ReportPdfDocument(
			reportId, "report.pdf", "text/plain", new byte[] {1}))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00028");
		assertThatThrownBy(() -> new ReportPdfDocument(
			reportId, "report.pdf", ReportPdfDocument.PDF_CONTENT_TYPE, null))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00028");
		assertThatThrownBy(() -> new ReportPdfDocument(
			reportId, "report.pdf", ReportPdfDocument.PDF_CONTENT_TYPE, new byte[0]))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00028");
	}

	/** 허용 크기를 초과한 PDF를 생성할 수 없는지 검증합니다. */
	@Test
	void PDF가_최대_크기를_초과하면_예외가_발생한다() {
		assertThatThrownBy(() -> document(new byte[ReportPdfDocument.MAX_CONTENT_SIZE_BYTES + 1]))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00027");
	}

	/** 테스트용 PDF 문서를 생성합니다. */
	private ReportPdfDocument document(final byte[] content) {
		final ReportId reportId = new ReportId("report");
		return ReportPdfDocument.builder()
			.reportId(reportId)
			.fileName(reportId.toPdfFileName())
			.contentType(ReportPdfDocument.PDF_CONTENT_TYPE)
			.content(content)
			.build();
	}
}
