package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.markdown.MarkdownImage.ImageAlignment.*;
import static kr.ai.tomas.reporting.markdown.MarkdownImage.ImageLength.*;

import kr.ai.tomas.reporting.markdown.MarkdownImage.ImageMargin;

/** H1과 함께 배치할 TOMAS 리포트 로고를 생성합니다. */
public enum TomasMarkdownLogo {
	;

	public static final String PATH = "logo-tomas.png";
	private static final int HEIGHT_PIXELS = 56;
	private static final int VERTICAL_MARGIN_PIXELS = 12;

	public static MarkdownImage create() {
		return MarkdownImage.of("TOMAS", PATH)
			.height(pixels(HEIGHT_PIXELS))
			.margin(ImageMargin.verticalHorizontal(pixels(VERTICAL_MARGIN_PIXELS), zero()))
			.alignment(LEFT);
	}
}
