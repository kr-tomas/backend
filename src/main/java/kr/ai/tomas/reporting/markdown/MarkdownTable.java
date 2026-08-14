package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** 열 정렬, 셀 이스케이프와 행 너비 검증을 담당하는 GFM Markdown 표입니다. */
public final class MarkdownTable implements MarkdownElement {
	private final List<Column> columns;
	private final List<List<Cell>> rows = new ArrayList<>();

	private MarkdownTable(final List<Column> columns) {
		if (hasInvalidColumns(columns)) {
			throw new ReportingException(INVALID_MARKDOWN_TABLE);
		}
		this.columns = List.copyOf(columns);
	}

	public static MarkdownTable of(final Column... columns) {
		return new MarkdownTable(columns == null ? null : Arrays.asList(columns));
	}

	public MarkdownTable row(final Cell... cells) {
		if (hasInvalidCells(cells)) {
			throw new ReportingException(INVALID_MARKDOWN_TABLE);
		}
		rows.add(List.copyOf(Arrays.asList(cells)));
		return this;
	}

	@Override
	public String toMarkdown() {
		final StringBuilder markdown = new StringBuilder()
			.append(row(columns.stream().map(column -> Cell.text(column.title())).toList()))
			.append('\n')
			.append("| ").append(columns.stream().map(column -> column.alignment().marker())
				.reduce((left, right) -> left + " | " + right).orElseThrow()).append(" |");
		rows.forEach(cells -> markdown.append('\n').append(row(cells)));
		return markdown.toString();
	}

	private static String row(final List<Cell> cells) {
		return "| " + cells.stream().map(Cell::toMarkdown)
			.reduce((left, right) -> left + " | " + right).orElseThrow() + " |";
	}

	private static boolean hasInvalidColumns(final List<Column> columns) {
		return columns == null || columns.isEmpty() || columns.stream().anyMatch(Objects::isNull);
	}

	private boolean hasInvalidCells(final Cell[] cells) {
		return cells == null || cells.length != columns.size() || Arrays.stream(cells).anyMatch(Objects::isNull);
	}

	public record Column(String title, Alignment alignment) {
		public Column {
			if (hasInvalidColumn(title, alignment)) {
				throw new ReportingException(INVALID_MARKDOWN_TABLE);
			}
		}

		private static boolean hasInvalidColumn(final String title, final Alignment alignment) {
			return title == null || title.isBlank() || alignment == null;
		}

		public static Column left(final String title) {
			return new Column(title, Alignment.LEFT);
		}

		public static Column center(final String title) {
			return new Column(title, Alignment.CENTER);
		}

		public static Column right(final String title) {
			return new Column(title, Alignment.RIGHT);
		}
	}

	public record Cell(String value, boolean code, boolean inline) {
		public Cell(final String value, final boolean code) {
			this(value, code, false);
		}

		public Cell {
			if (value == null) {
				throw new ReportingException(INVALID_MARKDOWN_TABLE);
			}
		}

		public static Cell text(final Object value) {
			return new Cell(String.valueOf(value), false);
		}

		public static Cell code(final Object value) {
			return new Cell(String.valueOf(value), true);
		}

		/** 이스케이프가 완료된 Markdown 인라인 객체를 표 셀에 추가합니다. */
		public static Cell inline(final MarkdownInline value) {
			if (value == null) {
				throw new ReportingException(INVALID_MARKDOWN_TABLE);
			}
			return new Cell(value.toMarkdown(), false, true);
		}

		private String toMarkdown() {
			final String escaped = (inline ? value : value.replace("\\", "\\\\"))
				.replace("|", "\\|").replace("\n", "<br />");
			return code ? '`' + escaped.replace("`", "\\`") + '`' : escaped;
		}
	}

	public enum Alignment {
		LEFT(":---"), CENTER(":---:"), RIGHT("---:");

		private final String marker;

		Alignment(final String marker) {
			this.marker = marker;
		}

		private String marker() {
			return marker;
		}
	}
}
