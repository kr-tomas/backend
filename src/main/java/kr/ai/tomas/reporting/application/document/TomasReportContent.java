package kr.ai.tomas.reporting.application.document;

import kr.ai.tomas.reporting.markdown.MarkdownContent;
import kr.ai.tomas.reporting.markdown.TomasMarkdownLogo;

/** TOMAS 브랜드 로고로 시작하는 공통 리포트 Markdown 구성을 제공합니다. */
public enum TomasReportContent {
	;

	public static final String LOGO_PATH = TomasMarkdownLogo.PATH;

	/** TOMAS 로고가 문서 최상단에 배치된 Markdown 내용을 생성합니다. */
	public static MarkdownContent create() {
		return MarkdownContent.create();
	}
}
