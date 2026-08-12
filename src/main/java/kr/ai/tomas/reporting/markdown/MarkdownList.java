package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.ArrayList;
import java.util.List;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** 순서 있는 목록과 순서 없는 목록의 항목 및 번호를 관리합니다. */
public final class MarkdownList implements MarkdownElement {
	private final Type type;
	private final List<Item> items = new ArrayList<>();

	private MarkdownList(final Type type) {
		this.type = type;
	}

	public static MarkdownList unordered() {
		return new MarkdownList(Type.UNORDERED);
	}

	public static MarkdownList ordered() {
		return new MarkdownList(Type.ORDERED);
	}

	public static MarkdownList alphabetic() {
		return new MarkdownList(Type.ALPHABETIC);
	}

	public MarkdownList item(final Object value) {
		return item(MarkdownText.plain(value));
	}

	public MarkdownList item(final MarkdownInline value) {
		return item(value, null);
	}

	public MarkdownList item(final Object value, final MarkdownList nestedList) {
		return item(MarkdownText.plain(value), nestedList);
	}

	public MarkdownList item(final MarkdownInline value, final MarkdownList nestedList) {
		if (value == null) {
			throw new ReportingException(INVALID_MARKDOWN_LIST);
		}
		items.add(new Item(value, nestedList));
		return this;
	}

	@Override
	public String toMarkdown() {
		if (items.isEmpty()) {
			throw new ReportingException(INVALID_MARKDOWN_LIST);
		}
		final List<String> lines = new ArrayList<>();
		for (int index = 0; index < items.size(); index++) {
			final Item item = items.get(index);
			lines.add(type.marker(index) + item.value().toMarkdown());
			if (item.nestedList() != null) {
				lines.add(indent(item.nestedList().toMarkdown(), type.marker(index).length()));
			}
		}
		return String.join("\n", lines);
	}

	private static String indent(final String markdown, final int spaces) {
		return markdown.lines()
			.map(line -> " ".repeat(spaces) + line)
			.reduce((left, right) -> left + '\n' + right)
			.orElseThrow();
	}

	private record Item(MarkdownInline value, MarkdownList nestedList) {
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
		},
		ALPHABETIC {
			@Override
			String marker(final int index) {
				return alphabeticSequence(index + 1) + ". ";
			}
		};

		abstract String marker(int index);

		private static String alphabeticSequence(final int sequence) {
			int value = sequence;
			final StringBuilder result = new StringBuilder();
			while (value > 0) {
				value--;
				result.append((char)('a' + value % 26));
				value /= 26;
			}
			return result.reverse().toString();
		}
	}
}
