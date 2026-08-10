package kr.ai.tomas.reporting.adapter.in.api;

import kr.ai.tomas.reporting.application.result.MarkdownDocumentResult;

public record MarkdownDocumentResponse(String fileName, long sizeInBytes) {
	/**
	 * 애플리케이션 결과를 Markdown 문서 API 응답으로 변환합니다.
	 *
	 * @param result Markdown 문서 저장 결과
	 * @return Markdown 문서 API 응답
	 */
	public static MarkdownDocumentResponse from(final MarkdownDocumentResult result) {
		return new MarkdownDocumentResponse(result.fileName(), result.sizeInBytes());
	}
}
