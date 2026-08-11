package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.ArrayList;
import java.util.List;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/**
 * Markdown 블록의 순서와 블록 사이의 공백을 관리하는 문서 객체입니다.
 * 호출부는 Markdown 구분자나 개행 규칙을 직접 다루지 않습니다.
 */
public final class MarkdownContent {
	private static final String BLOCK_SEPARATOR = "\n\n";
	private final List<MarkdownElement> elements = new ArrayList<>();

	public static MarkdownContent create() {
		return new MarkdownContent();
	}

	public MarkdownContent heading(final int level, final String text) {
		if (level < 1 || level > 6) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		final String content = requireText(text);
		return add(() -> "#".repeat(level) + ' ' + content);
	}

	public MarkdownContent paragraph(final String text) {
		final String content = requireText(text);
		return add(() -> content);
	}

	public MarkdownContent paragraph(final MarkdownInline inline) {
		return addInline(inline);
	}

	public MarkdownContent quote(final String text) {
		final String content = requireText(text);
		return add(() -> "> " + content.replace("\n", "\n> "));
	}

	public MarkdownContent quote(final MarkdownInline inline) {
		if (inline == null) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		return add(() -> "> " + inline.toMarkdown().replace("\n", "\n> "));
	}

	public MarkdownContent bulletList(final List<String> items) {
		if (items == null || items.isEmpty() || items.stream().anyMatch(item -> item == null || item.isBlank())) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		final MarkdownList list = MarkdownList.unordered();
		items.forEach(list::item);
		return add(list);
	}

	public MarkdownContent add(final MarkdownElement element) {
		if (element == null) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		elements.add(element);
		return this;
	}

	public String toMarkdown() {
		return elements.stream().map(MarkdownElement::toMarkdown)
			.reduce((left, right) -> left + BLOCK_SEPARATOR + right).orElse("") + (elements.isEmpty() ? "" : '\n');
	}

	private static String requireText(final String text) {
		if (text == null || text.isBlank()) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		return text;
	}

	private MarkdownContent addInline(final MarkdownInline inline) {
		if (inline == null) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		return add(inline::toMarkdown);
	}
}
