package kr.ai.tomas.reporting.adapter.out.config;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;
import static org.assertj.core.api.Assertions.*;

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
	private static final ClassPathResource TOMAS_LOGO_RESOURCE =
		new ClassPathResource("img/logo-tomas.png");
	private static final ClassPathResource KR_LOGO_RESOURCE =
		new ClassPathResource("img/logo-kr-toss-securities.png");
	private static final ClassPathResource EN_LOGO_RESOURCE =
		new ClassPathResource("img/logo-en-toss-securities.png");

	@TempDir
	Path tempDirectory;

	/**
	 * Markdown을 스타일이 포함된 XHTML로 변환하는지 검증합니다.
	 */
	@Test
	void Markdown을_PDF용_XHTML로_변환한다() {
		/* given */
		final PdfConfig config = createConfig();
		final String markdown = """
			[​](tomas-page:break)

			![TOMAS](logo-tomas.png "height=56px;align=left")

			![토스증권](logo-en-toss-securities.png "width=320px;height=80px;margin=16px 8px 4px 0;padding=8px;align=center")

			![왼쪽 로고](logo-kr-toss-securities.png "align=left")

			![오른쪽 로고](logo-kr-toss-securities.png "align=right")

			![일반 이미지](chart.png "미리보기")
			
			# 시장 리포트
			
			| 왼쪽 | 가운데 | 오른쪽 |
			| :--- | :---: | ---: |
			| LEFT | CENTER | RIGHT |

			[상승](tomas-text-color:red) / [**하락**](tomas-text-color:blue) / [사이트](https://example.com)
			""";
		log.info("Testing PDF XHTML configuration. markdownLength={}", markdown.length());

		/* when */
		final String html = config.toHtml(markdown);

		/* then */
		assertThat(html).contains("<h1>시장 리포트</h1>", "font-family: \"Pretender\"",
			"<img src=\"data:image/png;base64,", "alt=\"토스증권\"",
			"<div class=\"markdown-page-break\"></div>",
			"class=\"tomas-report-logo\"", "alt=\"TOMAS\"",
			"style=\"width: 320px; height: 80px; margin: 16px 8px 4px 0; padding: 8px; max-width: 320px; "
				+ "margin-left: auto; margin-right: auto\"",
			"alt=\"왼쪽 로고\" style=\"margin-left: 0; margin-right: auto\"",
			"alt=\"오른쪽 로고\" style=\"margin-left: auto; margin-right: 0\"",
			"width=\"320\"", "height=\"80\"",
			"src=\"chart.png\" alt=\"일반 이미지\" title=\"미리보기\"",
			"img { display: block; max-width: 100%; max-height: 220mm; height: auto; margin: 16px 0; }",
			"<th align=\"left\">왼쪽</th>", "<th align=\"center\">가운데</th>",
			"<th align=\"right\">오른쪽</th>",
			"th[align=\"left\"], td[align=\"left\"] { text-align: left; }",
			"th[align=\"center\"], td[align=\"center\"] { text-align: center; }",
			"th[align=\"right\"], td[align=\"right\"] { text-align: right; }",
			"<a class=\"markdown-text-red\">상승</a>",
			"<a class=\"markdown-text-blue\"><strong>하락</strong></a>",
			"<a rel=\"nofollow\" href=\"https://example.com\">사이트</a>",
			".markdown-text-red { color: #dc2626; }",
			".markdown-text-blue { color: #2563eb; }");
		assertThat(html).contains(
			"h2 { color: #1e3a8a; font-size: 18pt; line-height: 1.35",
			"page-break-after: avoid",
			"h2 + *, h3 + * { page-break-before: avoid; }",
			"p { margin: 0 0 12px; page-break-inside: auto; orphans: 3; widows: 3; }",
			"tr { page-break-inside: auto; }");
		assertThat(html).doesNotContain("width=\"160\"", "toss-securities-logo");
		assertThat(html).doesNotContain(
			"title=\"width=320px;height=80px;margin=16px 8px 4px 0;padding=8px;align=center\"");
		assertThat(config.canAccessExternalResource("data:image/png;base64,iVBORw0KGgo=", null)).isTrue();
		assertThat(config.canAccessExternalResource("https://example.com/logo.png", null)).isFalse();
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
			tempDirectory.resolve("pdf").toString(), missingFont, TOMAS_LOGO_RESOURCE,
			KR_LOGO_RESOURCE, EN_LOGO_RESOURCE))
			.isInstanceOf(ReportingException.class)
			.hasMessage(PDF_FONT_RESOURCE_NOT_FOUND.getMessage())
			.hasFieldOrPropertyWithValue("code", PDF_FONT_RESOURCE_NOT_FOUND.getCode())
			.hasCauseInstanceOf(IOException.class);
	}

	/** 토스증권 로고가 없으면 Reporting 오류로 변환하는지 검증합니다. */
	@Test
	void 토스증권_로고가_없으면_ReportingException이_발생한다() {
		final ClassPathResource missingLogo = new ClassPathResource("img/missing.png");

		assertThatThrownBy(() -> new PdfConfig(
			tempDirectory.resolve("markdown").toString(),
			tempDirectory.resolve("pdf").toString(), FONT_RESOURCE, TOMAS_LOGO_RESOURCE,
			missingLogo, EN_LOGO_RESOURCE))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", PDF_IMAGE_RESOURCE_NOT_FOUND.getCode())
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
		assertThatThrownBy(() -> new PdfConfig(
			null, "reports/pdf", FONT_RESOURCE, TOMAS_LOGO_RESOURCE, KR_LOGO_RESOURCE, EN_LOGO_RESOURCE))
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
			tempDirectory.resolve("pdf").toString(), FONT_RESOURCE, TOMAS_LOGO_RESOURCE,
			KR_LOGO_RESOURCE, EN_LOGO_RESOURCE);
	}
}
