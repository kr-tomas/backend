package kr.ai.tomas.reporting.markdown;

import java.math.BigDecimal;

/** 한 줄로 렌더링되는 Markdown 블록의 예상 높이를 밀리미터 단위로 제공합니다. */
public enum MarkdownBlockHeight {
	H1("19.93"),
	H2("19.16"),
	H3("15.38"),
	H4("12.81"),
	H5("11.78"),
	H6("10.23"),
	HORIZONTAL_RULE("12.96");

	private final BigDecimal millimeters;

	MarkdownBlockHeight(final String millimeters) {
		this.millimeters = new BigDecimal(millimeters);
	}

	public BigDecimal millimeters() {
		return millimeters;
	}

	public static MarkdownBlockHeight heading(final int level) {
		return values()[level - 1];
	}
}
