package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;
import static kr.ai.tomas.reporting.markdown.MarkdownTable.Cell.*;
import static kr.ai.tomas.reporting.markdown.MarkdownTable.Column.*;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.reporting.markdown.MarkdownTable.Cell;
import kr.ai.tomas.reporting.markdown.MarkdownTable.Column;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownTableTest {
	@Test
	void 표_정렬과_셀_이스케이프를_객체가_관리한다() {
		final MarkdownTable table = MarkdownTable.of(left("왼쪽"), center("가운데"), right("오른쪽"))
			.row(text("A|B"), code("value`1"), text("첫 줄\n둘째 줄"))
			.row(text("C\\D"), text(10), text("완료"));

		assertThat(table.toMarkdown()).isEqualTo("""
			| 왼쪽 | 가운데 | 오른쪽 |
			| :--- | :---: | ---: |
			| A\\|B | `value\\`1` | 첫 줄<br />둘째 줄 |
			| C\\\\D | 10 | 완료 |""");
		log.info("Generated Markdown table. markdown={}", table.toMarkdown());
	}

	@Test
	void 잘못된_표_구성은_ReportingException으로_처리한다() {
		assertInvalid(() -> MarkdownTable.of((Column[])null));
		assertInvalid(MarkdownTable::of);
		assertInvalid(() -> MarkdownTable.of((Column)null));
		assertInvalid(() -> new Column("", MarkdownTable.Alignment.LEFT));
		assertInvalid(() -> new Column("제목", null));
		assertInvalid(() -> new Cell(null, false));
		final MarkdownTable table = MarkdownTable.of(left("A"), right("B"));
		assertInvalid(() -> table.row((Cell[])null));
		assertInvalid(() -> table.row(text("한 개")));
		assertInvalid(() -> table.row(text("A"), null));
	}

	private void assertInvalid(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable)
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_TABLE.getCode());
	}
}
