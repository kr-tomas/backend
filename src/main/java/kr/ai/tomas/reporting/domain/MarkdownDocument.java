package kr.ai.tomas.reporting.domain;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

public record MarkdownDocument(String fileName, String content) {
	/**
	 * 파일명과 내용을 검증하여 Markdown 문서를 생성합니다.
	 *
	 * @param fileName 경로를 제외한 Markdown 파일명
	 * @param content Markdown 문서 내용
	 */
	public MarkdownDocument {
		fileName = validateFileName(fileName);
		content = validateContent(content);
	}

	/**
	 * Markdown 문서 파일명을 검증하고 앞뒤 공백을 제거합니다.
	 *
	 * @param fileName 검증할 파일명
	 * @return 정규화된 Markdown 파일명
	 * @throws ReportingException 파일명이 Markdown 파일 형식이 아닌 경우
	 */
	private static String validateFileName(final String fileName) {
		return new MarkdownFileName(fileName).value();
	}

	/**
	 * Markdown 문서 내용을 검증합니다.
	 *
	 * @param content 검증할 문서 내용
	 * @return 검증된 문서 내용
	 * @throws ReportingException 문서 내용이 없거나 비어 있는 경우
	 */
	private static String validateContent(final String content) {
		if (content == null) {
			throw new ReportingException(MARKDOWN_CONTENT_REQUIRED);
		}
		if (content.isBlank()) {
			throw new ReportingException(MARKDOWN_CONTENT_EMPTY);
		}
		return content;
	}
}
