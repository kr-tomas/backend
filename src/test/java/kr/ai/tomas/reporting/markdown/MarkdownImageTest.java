package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.markdown.MarkdownImage.ImageAlignment.*;
import static kr.ai.tomas.reporting.markdown.MarkdownImage.ImageLength.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.markdown.MarkdownImage.ImageLength;
import kr.ai.tomas.reporting.markdown.MarkdownImage.ImageMargin;
import kr.ai.tomas.reporting.markdown.MarkdownImage.ImagePadding;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownImageTest {
	@Test
	void 이미지_옵션을_메서드_체이닝으로_생성한다() {
		final MarkdownImage image = MarkdownImage.of("차트", "chart.png")
			.width(percent(80))
			.height(pixels(200))
			.margin(ImageMargin.verticalHorizontal(pixels(16), zero()))
			.padding(ImagePadding.all(pixels(8)))
			.alignment(CENTER);

		final String markdown = image.toMarkdown();

		assertThat(markdown).isEqualTo(
			"![차트](chart.png \"width=80%;height=200px;margin=16px 0;padding=8px;align=center\")");
		log.info("Generated Markdown image. markdown={}", markdown);
	}

	@Test
	void 선택하지_않은_옵션은_Markdown에_추가하지_않는다() {
		assertThat(MarkdownImage.of("차트", "chart.png").toMarkdown())
			.isEqualTo("![차트](chart.png)");
	}

	@Test
	void 지원하는_길이와_정렬_타입을_생성한다() {
		assertThat(millimeters(10).value()).isEqualTo("10mm");
		assertThat(ImageMargin.all(pixels(8)).value()).isEqualTo("8px");
		assertThat(ImagePadding.verticalHorizontal(pixels(8), pixels(4)).value()).isEqualTo("8px 4px");
		assertThat(List.of(LEFT, CENTER, RIGHT)).hasSize(3);
	}

	@Test
	void 잘못된_이미지_설정은_ReportingException으로_변환한다() {
		assertInvalid(() -> MarkdownImage.of("", "chart.png"));
		assertInvalid(() -> MarkdownImage.of("차트", "bad\".png"));
		assertInvalid(() -> pixels(-1));
		assertInvalid(() -> new ImageLength("auto"));
		assertInvalid(() -> new ImageMargin(null));
		assertInvalid(() -> new ImageMargin(List.of()));
		assertInvalid(() -> new ImageMargin(List.of(zero(), zero(), zero(), zero(), zero())));
		assertInvalid(() -> new ImagePadding(null));
		assertInvalid(() -> new ImagePadding(List.of()));
		assertInvalid(() -> new ImagePadding(List.of(zero(), zero(), zero(), zero(), zero())));
	}

	@Test
	void 이미지_높이와_상하_여백_및_패딩을_mm로_계산한다() {
		final MarkdownImage image = MarkdownImage.of("로고", "logo.png")
			.height(pixels(96))
			.margin(new ImageMargin(java.util.List.of(
				millimeters(10), millimeters(2), millimeters(5), millimeters(2))))
			.padding(ImagePadding.verticalHorizontal(millimeters(3), zero()));

		assertThat(image.estimatedHeightMillimeters()).contains(new java.math.BigDecimal("46.40"));
		assertThat(MarkdownImage.of("가변", "image.png").height(percent(50))
			.estimatedHeightMillimeters()).isEmpty();
		assertThat(MarkdownImage.of("미지정", "image.png").estimatedHeightMillimeters()).isEmpty();
		assertThat(MarkdownImage.of("여백", "image.png").height(millimeters(10))
			.margin(ImageMargin.all(percent(10))).estimatedHeightMillimeters()).isEmpty();
		assertThat(MarkdownImage.of("패딩", "image.png").height(millimeters(10))
			.padding(ImagePadding.all(percent(10))).estimatedHeightMillimeters()).isEmpty();
		assertThat(zero().toMillimeters()).contains(java.math.BigDecimal.ZERO);
		assertThat(millimeters(1).toMillimeters()).contains(new java.math.BigDecimal("1.0000"));
		assertThat(new ImageLength("1cm").toMillimeters()).contains(new java.math.BigDecimal("10.0000"));
		assertThat(new ImageLength("1in").toMillimeters()).contains(new java.math.BigDecimal("25.4000"));
		assertThat(new ImageLength("72pt").toMillimeters()).contains(new java.math.BigDecimal("25.4000"));
	}

	private void assertInvalid(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable)
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_IMAGE.getCode());
	}
}
