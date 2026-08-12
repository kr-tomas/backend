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

	@Test
	void 숫자와_영문_목록을_서로_중첩한다() {
		final String numericWithNumeric = MarkdownList.ordered()
			.item("첫 번째", MarkdownList.ordered().item("하위 1").item("하위 2"))
			.item("두 번째")
			.toMarkdown();
		final String alphabeticWithNumeric = MarkdownList.alphabetic()
			.item("첫 번째", MarkdownList.ordered().item("하위 1"))
			.item("두 번째")
			.toMarkdown();
		final String numericWithAlphabetic = MarkdownList.ordered()
			.item("첫 번째", MarkdownList.alphabetic().item("하위 a"))
			.item("두 번째")
			.toMarkdown();
		final String alphabeticWithAlphabetic = MarkdownList.alphabetic()
			.item("첫 번째", MarkdownList.alphabetic().item("하위 a"))
			.item("두 번째")
			.toMarkdown();

		assertThat(numericWithNumeric).isEqualTo("1. 첫 번째\n   1. 하위 1\n   2. 하위 2\n2. 두 번째");
		assertThat(alphabeticWithNumeric).isEqualTo("a. 첫 번째\n   1. 하위 1\nb. 두 번째");
		assertThat(numericWithAlphabetic).isEqualTo("1. 첫 번째\n   a. 하위 a\n2. 두 번째");
		assertThat(alphabeticWithAlphabetic).isEqualTo("a. 첫 번째\n   a. 하위 a\nb. 두 번째");
		log.info("Generated nested numeric and alphabetic Markdown lists.");
	}

	private void assertInvalid(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable).isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_LIST.getCode());
	}
}
