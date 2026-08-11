package kr.ai.tomas.reporting.markdown;

/** Markdown 인라인 문자에 적용할 수 있는 제한된 색상입니다. */
public enum MarkdownTextColor {
	RED("tomas-text-color:red", "markdown-text-red"),
	BLUE("tomas-text-color:blue", "markdown-text-blue");

	private final String destination;
	private final String cssClass;

	MarkdownTextColor(final String destination, final String cssClass) {
		this.destination = destination;
		this.cssClass = cssClass;
	}

	public String destination() {
		return destination;
	}

	public String cssClass() {
		return cssClass;
	}
}
