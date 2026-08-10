package kr.ai.tomas.reporting.application.command;

import kr.ai.tomas.reporting.domain.MarkdownDocument;

public record CreateMarkdownDocumentCommand(String fileName, String content) {
	/**
	 * 명령을 검증된 Markdown 문서 도메인 객체로 변환합니다.
	 *
	 * @return Markdown 문서
	 */
	public MarkdownDocument toDomain() {
		return new MarkdownDocument(fileName, content);
	}
}
