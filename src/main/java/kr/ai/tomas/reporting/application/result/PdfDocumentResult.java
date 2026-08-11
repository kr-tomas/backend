package kr.ai.tomas.reporting.application.result;

import kr.ai.tomas.reporting.domain.SavedPdfDocument;

public record PdfDocumentResult(String fileName, long sizeInBytes) {
	/**
	 * 저장된 PDF 문서를 애플리케이션 결과로 변환합니다.
	 *
	 * @param document 저장된 PDF 문서
	 * @return PDF 문서 변환 결과
	 */
	public static PdfDocumentResult from(final SavedPdfDocument document) {
		return new PdfDocumentResult(document.fileName(), document.sizeInBytes());
	}
}
