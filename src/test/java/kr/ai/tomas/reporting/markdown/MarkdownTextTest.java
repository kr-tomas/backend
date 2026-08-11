package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownTextTest {
	@Test
	void 일반문자_강조_기울임_URL을_조합한다() {
		final String markdown = MarkdownText.create()
			.text("가격 [원]: ")
			.bold("중요**값")
			.text(" / ")
			.italic("*기울임*")
			.text(" / ")
			.link("공식 [사이트]", "https://example.com/reports(1)?type=all")
			.toMarkdown();

		assertThat(markdown).isEqualTo(
			"가격 \\[원\\]: **중요\\*\\*값** / *\\*기울임\\** / "
				+ "[공식 \\[사이트\\]](https://example.com/reports%281%29?type=all)");
		log.info("Generated emphasized Markdown text. markdown={}", markdown);
	}

	@Test
	void 일반_문자_팩터리로_객체값을_변환한다() {
		assertThat(MarkdownText.plain(100).toMarkdown()).isEqualTo("100");
		assertThat(MarkdownText.plain("`code` <tag>").toMarkdown())
			.isEqualTo("\\`code\\` \\<tag\\>");
	}

	@Test
	void 잘못된_문자와_URL은_ReportingException으로_처리한다() {
		assertInline(() -> MarkdownText.create().toMarkdown());
		assertInline(() -> MarkdownText.create().text(null));
		assertInline(() -> MarkdownText.create().bold(" "));
		assertLink(() -> MarkdownText.create().link("사이트", null));
		assertLink(() -> MarkdownText.create().link("사이트", "relative/path"));
		assertLink(() -> MarkdownText.create().link("사이트", "ftp://example.com/file"));
	}

	private void assertInline(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable).isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_INLINE.getCode());
	}

	private void assertLink(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable).isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_LINK.getCode());
	}
}
