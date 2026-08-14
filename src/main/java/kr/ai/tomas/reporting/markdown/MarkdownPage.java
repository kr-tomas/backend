package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.ArrayList;
import java.util.List;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** A4 한 페이지의 Markdown 블록 순서와 불필요한 빈 줄을 관리합니다. */
public final class MarkdownPage implements MarkdownElement {
	private static final String BLOCK_SEPARATOR = "\n\n";
	private final MarkdownPageSize size;
	private final List<MarkdownElement> elements = new ArrayList<>();

	private MarkdownPage(final MarkdownPageSize size) {
		this.size = size;
	}

	public static MarkdownPage a4() {
		return new MarkdownPage(MarkdownPageSize.A4);
	}

	/** H1을 추가하며 TOMAS 로고 포함 여부를 선택합니다. */
	public MarkdownPage heading1(final String text, final boolean includeLogo) {
		if (includeLogo) {
			add(TomasMarkdownLogo.create());
		}
		return add(MarkdownHeading.h1(text));
	}

	public MarkdownPage heading(final int level, final String text) {
		return add(MarkdownHeading.of(level, text));
	}

	public MarkdownPage paragraph(final String text) {
		if (text == null || text.isBlank()) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		return add(() -> text);
	}

	public MarkdownPage paragraph(final MarkdownInline inline) {
		return addInline(inline);
	}

	public MarkdownPage quote(final String text) {
		if (text == null || text.isBlank()) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		return add(() -> "> " + text.replace("\n", "\n> "));
	}

	public MarkdownPage quote(final MarkdownInline inline) {
		if (inline == null) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		return add(() -> "> " + inline.toMarkdown().replace("\n", "\n> "));
	}

	public MarkdownPage bulletList(final List<String> items) {
		if (hasInvalidItems(items)) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		final MarkdownList list = MarkdownList.unordered();
		items.forEach(list::item);
		return add(list);
	}

	public MarkdownPage add(final MarkdownElement element) {
		if (element == null) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		if (isRedundantBlankLine(element)) {
			return this;
		}
		elements.add(element);
		return this;
	}

	public MarkdownPageSize size() {
		return size;
	}

	public boolean isEmpty() {
		return elements.isEmpty() || lastContentIndex() == 0;
	}

	@Override
	public String toMarkdown() {
		final int lastContentIndex = lastContentIndex();
		return elements.stream().limit(lastContentIndex).map(MarkdownElement::toMarkdown)
			.reduce((left, right) -> left + BLOCK_SEPARATOR + right).orElse("");
	}

	private int lastContentIndex() {
		int index = elements.size();
		while (index > 0 && elements.get(index - 1) instanceof MarkdownBlankLine) {
			index--;
		}
		return index;
	}

	private MarkdownPage addInline(final MarkdownInline inline) {
		if (inline == null) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		return add(inline::toMarkdown);
	}

	private boolean isRedundantBlankLine(final MarkdownElement element) {
		return element instanceof MarkdownBlankLine
			&& (elements.isEmpty() || elements.getLast() instanceof MarkdownBlankLine);
	}

	private static boolean hasInvalidItems(final List<String> items) {
		return items == null
			|| items.isEmpty()
			|| items.stream().anyMatch(item -> item == null || item.isBlank());
	}
}
