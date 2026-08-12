package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.ArrayList;
import java.util.List;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** A4 Markdown 페이지 목록과 페이지 사이의 나눔을 관리하는 문서 객체입니다. */
public final class MarkdownContent {
	private static final String BLOCK_SEPARATOR = "\n\n";
	private final List<MarkdownPage> pages = new ArrayList<>();

	private MarkdownContent() {
		pages.add(MarkdownPage.a4());
	}

	public static MarkdownContent create() {
		return new MarkdownContent();
	}

	/** H1을 새 페이지에서 시작하며 TOMAS 로고 포함 여부를 선택합니다. */
	public MarkdownContent heading1(final String text, final boolean includeLogo) {
		if (!currentPage().isEmpty()) {
			pages.add(MarkdownPage.a4());
		}
		currentPage().heading1(text, includeLogo);
		return this;
	}

	public MarkdownContent heading(final int level, final String text) {
		if (level == 1) {
			return heading1(text, false);
		}
		currentPage().heading(level, text);
		return this;
	}

	public MarkdownContent paragraph(final String text) {
		currentPage().paragraph(text);
		return this;
	}

	public MarkdownContent paragraph(final MarkdownInline inline) {
		currentPage().paragraph(inline);
		return this;
	}

	public MarkdownContent quote(final String text) {
		currentPage().quote(text);
		return this;
	}

	public MarkdownContent quote(final MarkdownInline inline) {
		currentPage().quote(inline);
		return this;
	}

	public MarkdownContent bulletList(final List<String> items) {
		currentPage().bulletList(items);
		return this;
	}

	public MarkdownContent add(final MarkdownElement element) {
		if (element instanceof MarkdownPageBreak) {
			return pageBreak();
		}
		currentPage().add(element);
		return this;
	}

	public MarkdownContent addPage(final MarkdownPage page) {
		if (page == null || page.isEmpty()) {
			throw new ReportingException(INVALID_MARKDOWN_CONTENT_ELEMENT);
		}
		if (pages.size() == 1 && currentPage().isEmpty()) {
			pages.set(0, page);
		} else {
			pages.add(page);
		}
		return this;
	}

	public MarkdownContent pageBreak() {
		if (!currentPage().isEmpty()) {
			pages.add(MarkdownPage.a4());
		}
		return this;
	}

	public List<MarkdownPage> pages() {
		return List.copyOf(pages);
	}

	public String toMarkdown() {
		final List<MarkdownPage> contentPages = pages.stream().filter(page -> !page.isEmpty()).toList();
		return contentPages.stream().map(MarkdownPage::toMarkdown)
			.reduce((left, right) -> left + BLOCK_SEPARATOR + MarkdownPageBreak.INSTANCE.toMarkdown()
				+ BLOCK_SEPARATOR + right)
			.map(markdown -> markdown + '\n')
			.orElse("");
	}

	private MarkdownPage currentPage() {
		return pages.getLast();
	}
}
