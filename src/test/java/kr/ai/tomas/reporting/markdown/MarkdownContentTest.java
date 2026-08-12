package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownContentTest {
	@Test
	void Markdown_블록의_문법과_간격을_객체가_관리한다() {
		final String markdown = MarkdownContent.create()
			.heading(1, "제목")
			.paragraph("첫 문단")
			.paragraph(MarkdownText.create().text("객체 문단"))
			.quote("첫 줄\n둘째 줄")
			.bulletList(List.of("항목 1", "항목 2"))
			.heading(6, "가장 작은 제목")
			.toMarkdown();

		assertThat(markdown).isEqualTo("""
			# 제목

			첫 문단

			객체 문단

			> 첫 줄
			> 둘째 줄

			- 항목 1
			- 항목 2

			###### 가장 작은 제목
			""");
		log.info("Generated Markdown content. length={}", markdown.length());
	}

	@Test
	void 요소가_없는_Markdown은_빈_문자열이다() {
		assertThat(MarkdownContent.create().toMarkdown()).isEmpty();
	}

	@Test
	void 잘못된_Markdown_요소는_ReportingException으로_처리한다() {
		assertInvalid(() -> MarkdownContent.create().heading(0, "제목"));
		assertInvalid(() -> MarkdownContent.create().heading(7, "제목"));
		assertInvalid(() -> MarkdownContent.create().paragraph(" "));
		assertInvalid(() -> MarkdownContent.create().quote(" "));
		assertInvalid(() -> MarkdownContent.create().paragraph((MarkdownInline)null));
		assertInvalid(() -> MarkdownContent.create().quote((MarkdownInline)null));
		assertInvalid(() -> MarkdownContent.create().add(null));
		assertInvalid(() -> MarkdownContent.create().bulletList(null));
		assertInvalid(() -> MarkdownContent.create().bulletList(List.of()));
		assertInvalid(() -> MarkdownContent.create().bulletList(Arrays.asList("정상", null)));
	}

	@Test
	void 문서에_A4_페이지를_교체하거나_추가한다() {
		final MarkdownPage firstPage = MarkdownPage.a4().paragraph("첫 페이지");
		final MarkdownPage secondPage = MarkdownPage.a4().paragraph("두 번째 페이지");
		final MarkdownContent content = MarkdownContent.create()
			.pageBreak()
			.addPage(firstPage)
			.addPage(secondPage);

		assertThat(content.pages()).containsExactly(firstPage, secondPage);
		assertThat(content.toMarkdown()).contains("첫 페이지", "두 번째 페이지");
		assertInvalid(() -> MarkdownContent.create().addPage(null));
		assertInvalid(() -> MarkdownContent.create().addPage(MarkdownPage.a4()));
	}

	@Test
	void 시작과_끝_및_페이지_나눔_주변의_불필요한_빈_줄을_제거한다() {
		final String markdown = MarkdownContent.create()
			.add(MarkdownBlankLine.one())
			.paragraph("첫 내용")
			.add(MarkdownBlankLine.one())
			.add(MarkdownBlankLine.one())
			.add(MarkdownPageBreak.INSTANCE)
			.add(MarkdownBlankLine.one())
			.paragraph("다음 내용")
			.add(MarkdownBlankLine.one())
			.toMarkdown();

		assertThat(markdown).isEqualTo("첫 내용\n\n[\u200B](tomas-page:break)\n\n다음 내용\n");
		assertThat(markdown).doesNotContain("\n\n\n");
	}

	private void assertInvalid(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable)
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_CONTENT_ELEMENT.getCode());
	}
}
