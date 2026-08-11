package kr.ai.tomas.reporting.markdown;

/** Markdown 문서에 삽입할 수 있는 요소의 공통 계약입니다. */
public interface MarkdownElement {
	String toMarkdown();
}
