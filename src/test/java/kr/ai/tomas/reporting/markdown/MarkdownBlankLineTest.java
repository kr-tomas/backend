package kr.ai.tomas.reporting.markdown;

import static org.assertj.core.api.Assertions.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownBlankLineTest {
	@Test
	void 기본값으로_빈줄_한개를_생성한다() {
		final String markdown = MarkdownBlankLine.one().toMarkdown();

		assertThat(markdown).isEqualTo("&nbsp;");
		log.info("Generated Markdown blank line. length={}", markdown.length());
	}

	@Test
	void 지정한_개수만큼_빈줄을_생성한다() {
		assertThat(MarkdownBlankLine.of(2).toMarkdown())
			.isEqualTo("&nbsp;\n\n&nbsp;");
	}

	@Test
	void 빈줄_개수가_1보다_작으면_예외가_발생한다() {
		assertThatThrownBy(() -> MarkdownBlankLine.of(0))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_BLANK_LINE.getCode());
	}
}
