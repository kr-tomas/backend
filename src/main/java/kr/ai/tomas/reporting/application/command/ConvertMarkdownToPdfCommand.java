package kr.ai.tomas.reporting.application.command;

import kr.ai.tomas.reporting.domain.MarkdownFileName;

public record ConvertMarkdownToPdfCommand(String markdownFileName) {
	/**
	 * 명령의 파일명을 검증된 Markdown 파일명으로 변환합니다.
	 *
	 * @return 검증된 Markdown 파일명
	 */
	public MarkdownFileName toMarkdownFileName() {
		return new MarkdownFileName(markdownFileName);
	}
}
