package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** 제목 수준, 문법과 한 줄 예상 높이를 관리하는 Markdown 제목입니다. */
public final class MarkdownHeading implements MarkdownElement {
	private final int level;
	private final String text;

	private MarkdownHeading(final int level, final String text) {
		if (hasInvalidHeading(level, text)) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		this.level = level;
		this.text = text;
	}

	private static boolean hasInvalidHeading(final int level, final String text) {
		return level < 1 || level > 6 || text == null || text.isBlank();
	}

	public static MarkdownHeading of(final int level, final String text) {
		return new MarkdownHeading(level, text);
	}

	public static MarkdownHeading h1(final String text) {
		return of(1, text);
	}

	public static MarkdownHeading h2(final String text) {
		return of(2, text);
	}

	public MarkdownBlockHeight estimatedHeight() {
		return MarkdownBlockHeight.heading(level);
	}

	@Override
	public String toMarkdown() {
		return "#".repeat(level) + ' ' + text;
	}
}
