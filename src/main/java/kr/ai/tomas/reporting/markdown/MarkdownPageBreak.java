package kr.ai.tomas.reporting.markdown;

/** PDF 렌더링 시 다음 A4 페이지에서 콘텐츠를 시작하는 명시적 페이지 나눔입니다. */
public enum MarkdownPageBreak implements MarkdownElement {
	INSTANCE;

	public static final String DESTINATION = "tomas-page:break";
	private static final String ZERO_WIDTH_SPACE = "\u200B";

	@Override
	public String toMarkdown() {
		return '[' + ZERO_WIDTH_SPACE + "](" + DESTINATION + ')';
	}
}
