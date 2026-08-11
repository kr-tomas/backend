package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownListTest {
	@Test
	void 순서_없는_목록과_순서_있는_목록을_생성한다() {
		final String unordered = MarkdownList.unordered()
			.item("첫 번째")
			.item(MarkdownText.create().bold("강조 항목"))
			.toMarkdown();
		final String ordered = MarkdownList.ordered().item("준비").item("실행").toMarkdown();

		assertThat(unordered).isEqualTo("- 첫 번째\n- **강조 항목**");
		assertThat(ordered).isEqualTo("1. 준비\n2. 실행");
		log.info("Generated Markdown lists. unorderedLength={}, orderedLength={}",
			unordered.length(), ordered.length());
	}

	@Test
	void 잘못된_목록은_ReportingException으로_처리한다() {
		assertInvalid(() -> MarkdownList.unordered().toMarkdown());
		assertInvalid(() -> MarkdownList.ordered().item((MarkdownInline)null));
	}

	private void assertInvalid(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable).isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_LIST.getCode());
	}
}
