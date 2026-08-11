package kr.ai.tomas.reporting.markdown;

/** 문단, 인용문, 목록과 표 셀 안에서 사용할 수 있는 인라인 Markdown 요소입니다. */
public interface MarkdownInline {
	String toMarkdown();
}
