package kr.ai.tomas.reporting.adapter.out.pdf.config;

import static org.assertj.core.api.Assertions.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class PdfConfigTest {
	private static final ClassPathResource FONT_RESOURCE =
		new ClassPathResource("fonts/Pretendard-Regular.ttf");

	@TempDir
	Path tempDirectory;

	/**
	 * Markdown을 스타일이 포함된 XHTML로 변환하는지 검증합니다.
	 */
	@Test
	void Markdown을_PDF용_XHTML로_변환한다() {
		/* given */
		final PdfConfig config = createConfig();
		final String markdown = "# 시장 리포트";
		log.info("Testing PDF XHTML configuration. markdownLength={}", markdown.length());

		/* when */
		final String html = config.toHtml(markdown);

		/* then */
		assertThat(html).contains("<h1>시장 리포트</h1>", "font-family: \"Pretendard\"");
		log.info("PDF XHTML configuration result. htmlLength={}", html.length());
	}

	/**
	 * Markdown 내용이 없으면 Reporting 오류로 변환하는지 검증합니다.
	 */
	@Test
	void Markdown_내용이_없으면_ReportingException이_발생한다() {
		/* given */
		final PdfConfig config = createConfig();
		log.info("Testing missing Markdown content in PDF configuration.");

		/* when & then */
		assertThatThrownBy(() -> config.toHtml(null))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", MARKDOWN_CONTENT_REQUIRED.getCode());
	}

	/**
	 * PDF용 폰트 리소스가 없으면 Reporting 오류로 변환하는지 검증합니다.
	 */
	@Test
	void PDF_폰트가_없으면_ReportingException이_발생한다() {
		/* given */
		final ClassPathResource missingFont = new ClassPathResource("fonts/missing.ttf");
		log.info("Testing missing PDF font resource. resource={}", missingFont.getPath());

		/* when & then */
		assertThatThrownBy(() -> new PdfConfig(
			tempDirectory.resolve("markdown").toString(),
			tempDirectory.resolve("pdf").toString(), missingFont))
			.isInstanceOf(ReportingException.class)
			.hasMessage(PDF_FONT_RESOURCE_NOT_FOUND.getMessage())
			.hasFieldOrPropertyWithValue("code", PDF_FONT_RESOURCE_NOT_FOUND.getCode())
			.hasCauseInstanceOf(IOException.class);
	}

	/**
	 * PDF 저장 경로 설정이 없으면 Reporting 오류로 변환하는지 검증합니다.
	 */
	@Test
	void PDF_저장_경로가_없으면_ReportingException이_발생한다() {
		/* given */
		log.info("Testing invalid PDF storage configuration.");

		/* when & then */
		assertThatThrownBy(() -> new PdfConfig(null, "reports/pdf", FONT_RESOURCE))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", PDF_CONFIGURATION_INVALID.getCode())
			.hasCauseInstanceOf(NullPointerException.class);
	}

	/**
	 * 테스트용 PDF 설정을 생성합니다.
	 *
	 * @return PDF 설정
	 */
	private PdfConfig createConfig() {
		return new PdfConfig(
			tempDirectory.resolve("markdown").toString(),
			tempDirectory.resolve("pdf").toString(), FONT_RESOURCE);
	}
}
