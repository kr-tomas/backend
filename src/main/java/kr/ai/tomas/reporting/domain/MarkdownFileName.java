package kr.ai.tomas.reporting.domain;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.regex.Pattern;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

public record MarkdownFileName(String value) {
	private static final Pattern FILE_NAME_PATTERN = Pattern.compile("[\\p{L}\\p{N}._ -]+\\.md");

	/**
	 * 경로를 제외한 Markdown 파일명을 검증하고 정규화합니다.
	 *
	 * @param value Markdown 파일명
	 * @throws ReportingException 파일명이 없거나 형식이 올바르지 않은 경우
	 */
	public MarkdownFileName {
		if (value == null) {
			throw new ReportingException(MARKDOWN_FILE_NAME_REQUIRED);
		}
		value = value.trim();
		if (!FILE_NAME_PATTERN.matcher(value).matches()) {
			throw new ReportingException(INVALID_MARKDOWN_FILE_NAME);
		}
	}

	/**
	 * Markdown 확장자를 PDF 확장자로 변경합니다.
	 *
	 * @return PDF 파일명
	 */
	public String toPdfFileName() {
		return value.substring(0, value.length() - 3) + ".pdf";
	}
}
