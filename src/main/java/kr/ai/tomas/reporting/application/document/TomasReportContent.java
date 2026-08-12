package kr.ai.tomas.reporting.application.document;

import static kr.ai.tomas.reporting.markdown.MarkdownImage.ImageAlignment.*;
import static kr.ai.tomas.reporting.markdown.MarkdownImage.ImageLength.*;

import kr.ai.tomas.reporting.markdown.MarkdownContent;
import kr.ai.tomas.reporting.markdown.MarkdownImage;
import kr.ai.tomas.reporting.markdown.MarkdownImage.ImageMargin;

/** TOMAS 브랜드 로고로 시작하는 공통 리포트 Markdown 구성을 제공합니다. */
public enum TomasReportContent {
	;

	public static final String LOGO_PATH = "logo-tomas.png";
	private static final int LOGO_HEIGHT_PIXELS = 56;
	private static final int LOGO_VERTICAL_MARGIN_PIXELS = 12;

	/** TOMAS 로고가 문서 최상단에 배치된 Markdown 내용을 생성합니다. */
	public static MarkdownContent create() {
		return MarkdownContent.create()
			.add(MarkdownImage.of("TOMAS", LOGO_PATH)
				.height(pixels(LOGO_HEIGHT_PIXELS))
				.margin(ImageMargin.verticalHorizontal(pixels(LOGO_VERTICAL_MARGIN_PIXELS), zero()))
				.alignment(LEFT));
	}
}
