package kr.ai.tomas.reporting.markdown;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class MarkdownPageTest {
	private static final Logger log = LoggerFactory.getLogger(MarkdownPageTest.class);

	@Test
	void A4_콘텐츠_영역과_블록_높이를_제공한다() {
		final MarkdownPage page = MarkdownPage.a4();

		assertThat(page.size().contentWidthMillimeters()).isEqualByComparingTo(new BigDecimal("174"));
		assertThat(page.size().contentHeightMillimeters()).isEqualByComparingTo(new BigDecimal("255"));
		assertThat(page.size().cssPageSize()).isEqualTo("A4");
		assertThat(MarkdownHeading.h1("제목").estimatedHeight().millimeters())
			.isEqualByComparingTo(new BigDecimal("19.93"));
		assertThat(MarkdownHeading.h2("부제목").estimatedHeight().millimeters())
			.isEqualByComparingTo(new BigDecimal("19.16"));
		assertThat(MarkdownBlockHeight.H4.millimeters()).isEqualByComparingTo(new BigDecimal("12.81"));
		assertThat(MarkdownBlockHeight.H6.millimeters()).isEqualByComparingTo(new BigDecimal("10.23"));
		assertThat(MarkdownBlockHeight.HORIZONTAL_RULE.millimeters())
			.isEqualByComparingTo(new BigDecimal("12.96"));
		log.info("A4 Markdown page metrics verified. contentHeightMm={}",
			page.size().contentHeightMillimeters());
	}

	@Test
	void 페이지에서_모든_Markdown_콘텐츠를_구성한다() {
		final String markdown = MarkdownPage.a4()
			.heading(1, "로고 없는 제목")
			.heading(2, "부제목")
			.paragraph("문단")
			.paragraph(MarkdownText.create().text("인라인 문단"))
			.quote("인용")
			.quote(MarkdownText.create().text("인라인 인용"))
			.bulletList(java.util.List.of("목록"))
			.add(MarkdownHorizontalRule.INSTANCE)
			.toMarkdown();

		assertThat(markdown).contains(
			"# 로고 없는 제목", "## 부제목", "문단", "인라인 문단",
			"> 인용", "> 인라인 인용", "- 목록", "---");
	}

	@Test
	void 모든_H1과_명시적_페이지_나눔에_페이지_마커를_추가한다() {
		final MarkdownContent content = MarkdownContent.create()
			.heading1("첫 페이지", false)
			.paragraph("본문")
			.heading1("두 번째 페이지", false)
			.pageBreak()
			.paragraph("세 번째 페이지");
		final String markdown = content.toMarkdown();

		assertThat(markdown.split(MarkdownPageBreak.DESTINATION, -1)).hasSize(3);
		assertThat(content.pages()).hasSize(3);
	}
}
