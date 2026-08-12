package kr.ai.tomas.reporting.markdown;

import java.math.BigDecimal;

/** Markdown PDF 페이지의 용지 크기와 콘텐츠 영역을 정의합니다. */
public enum MarkdownPageSize {
	A4(210, 297, 20, 18, 22, 18);

	private final BigDecimal widthMillimeters;
	private final BigDecimal heightMillimeters;
	private final BigDecimal topMarginMillimeters;
	private final BigDecimal rightMarginMillimeters;
	private final BigDecimal bottomMarginMillimeters;
	private final BigDecimal leftMarginMillimeters;

	MarkdownPageSize(
		final int widthMillimeters,
		final int heightMillimeters,
		final int topMarginMillimeters,
		final int rightMarginMillimeters,
		final int bottomMarginMillimeters,
		final int leftMarginMillimeters
	) {
		this.widthMillimeters = BigDecimal.valueOf(widthMillimeters);
		this.heightMillimeters = BigDecimal.valueOf(heightMillimeters);
		this.topMarginMillimeters = BigDecimal.valueOf(topMarginMillimeters);
		this.rightMarginMillimeters = BigDecimal.valueOf(rightMarginMillimeters);
		this.bottomMarginMillimeters = BigDecimal.valueOf(bottomMarginMillimeters);
		this.leftMarginMillimeters = BigDecimal.valueOf(leftMarginMillimeters);
	}

	public BigDecimal contentWidthMillimeters() {
		return widthMillimeters.subtract(leftMarginMillimeters).subtract(rightMarginMillimeters);
	}

	public BigDecimal contentHeightMillimeters() {
		return heightMillimeters.subtract(topMarginMillimeters).subtract(bottomMarginMillimeters);
	}

	public String cssPageSize() {
		return name();
	}
}
