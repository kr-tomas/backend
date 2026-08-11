package kr.ai.tomas.reporting.application.result;

import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;

public record MarkdownDocumentResult(String fileName, long sizeInBytes) {
	/**
	 * 저장된 Markdown 문서를 애플리케이션 결과로 변환합니다.
	 *
	 * @param document 저장된 Markdown 문서
	 * @return Markdown 문서 저장 결과
	 */
	public static MarkdownDocumentResult from(final SavedMarkdownDocument document) {
		return new MarkdownDocumentResult(document.fileName(), document.sizeInBytes());
	}
}
