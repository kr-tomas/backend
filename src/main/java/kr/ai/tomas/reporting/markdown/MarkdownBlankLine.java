package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** Markdown과 PDF에서 높이가 유지되는 빈 줄을 생성합니다. */
public final class MarkdownBlankLine implements MarkdownElement {
	private static final String BLANK_LINE = "&nbsp;";

	private final int count;

	private MarkdownBlankLine(final int count) {
		if (count < 1) {
			throw new ReportingException(INVALID_MARKDOWN_BLANK_LINE);
		}
		this.count = count;
	}

	public static MarkdownBlankLine one() {
		return new MarkdownBlankLine(1);
	}

	public static MarkdownBlankLine of(final int count) {
		return new MarkdownBlankLine(count);
	}

	/** 설정한 개수만큼 빈 Markdown 문단을 생성합니다. */
	@Override
	public String toMarkdown() {
		return (BLANK_LINE + "\n\n").repeat(count).stripTrailing();
	}
}
