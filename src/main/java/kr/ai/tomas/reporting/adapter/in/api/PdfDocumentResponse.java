package kr.ai.tomas.reporting.adapter.in.api;

import kr.ai.tomas.reporting.application.result.PdfDocumentResult;

public record PdfDocumentResponse(String fileName, long sizeInBytes) {
	/**
	 * 애플리케이션 결과를 PDF 문서 API 응답으로 변환합니다.
	 *
	 * @param result PDF 문서 변환 결과
	 * @return PDF 문서 API 응답
	 */
	public static PdfDocumentResponse from(final PdfDocumentResult result) {
		return new PdfDocumentResponse(result.fileName(), result.sizeInBytes());
	}
}
