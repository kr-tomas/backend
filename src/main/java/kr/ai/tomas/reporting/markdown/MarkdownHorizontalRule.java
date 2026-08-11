package kr.ai.tomas.reporting.markdown;

/** 문서의 주제 전환을 나타내는 수평선입니다. */
public enum MarkdownHorizontalRule implements MarkdownElement {
	INSTANCE;

	@Override
	public String toMarkdown() {
		return "---";
	}
}
