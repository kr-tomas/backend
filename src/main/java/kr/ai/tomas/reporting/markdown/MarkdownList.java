package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.ArrayList;
import java.util.List;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** 순서 있는 목록과 순서 없는 목록의 항목 및 번호를 관리합니다. */
public final class MarkdownList implements MarkdownElement {
	private final Type type;
	private final List<MarkdownInline> items = new ArrayList<>();

	private MarkdownList(final Type type) {
		this.type = type;
	}

	public static MarkdownList unordered() {
		return new MarkdownList(Type.UNORDERED);
	}

	public static MarkdownList ordered() {
		return new MarkdownList(Type.ORDERED);
	}

	public MarkdownList item(final Object value) {
		return item(MarkdownText.plain(value));
	}

	public MarkdownList item(final MarkdownInline value) {
		if (value == null) {
			throw new ReportingException(INVALID_MARKDOWN_LIST);
		}
		items.add(value);
		return this;
	}

	@Override
	public String toMarkdown() {
		if (items.isEmpty()) {
			throw new ReportingException(INVALID_MARKDOWN_LIST);
		}
		final List<String> lines = new ArrayList<>();
		for (int index = 0; index < items.size(); index++) {
			lines.add(type.marker(index) + items.get(index).toMarkdown());
		}
		return String.join("\n", lines);
	}

	private enum Type {
		UNORDERED {
			@Override
			String marker(final int index) {
				return "- ";
			}
		},
		ORDERED {
			@Override
			String marker(final int index) {
				return index + 1 + ". ";
			}
		};

		abstract String marker(int index);
	}
}
