package kr.ai.tomas.reporting.adapter.out.config;

import static com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle.*;
import static com.openhtmltopdf.outputdevice.helper.ExternalResourceControlPriority.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Image;
import org.commonmark.node.Link;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import com.openhtmltopdf.outputdevice.helper.ExternalResourceType;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.reporting.markdown.MarkdownPageBreak;
import kr.ai.tomas.reporting.markdown.MarkdownTextColor;
import kr.ai.tomas.reporting.markdown.TomasMarkdownLogo;
import lombok.Getter;

@Getter
@Configuration
public class PdfConfig {
	private static final List<Extension> EXTENSIONS = List.of(TablesExtension.create());
	private static final Parser PARSER = Parser.builder().extensions(EXTENSIONS).build();
	private static final String PNG_DATA_URI_PREFIX = "data:image/png;base64,";
	private static final Set<String> IMAGE_OPTIONS = Set.of("width", "height", "margin", "padding", "align");
	private static final Set<String> IMAGE_ALIGNMENTS = Set.of("left", "center", "right");
	private static final Map<String, String> IMAGE_ALIGNMENT_STYLES = Map.of(
		"left", "margin-left: 0; margin-right: auto",
		"center", "margin-left: auto; margin-right: auto",
		"right", "margin-left: auto; margin-right: 0");
	private static final Pattern IMAGE_SIZE_PATTERN = Pattern.compile(
		"auto|0|[0-9]+(?:\\.[0-9]+)?(?:px|%|mm|cm|in|pt)");
	private static final Pattern IMAGE_MARGIN_PATTERN = Pattern.compile(
		"(?:auto|0|[0-9]+(?:\\.[0-9]+)?(?:px|%|mm|cm|in|pt))"
			+ "(?:\\s+(?:auto|0|[0-9]+(?:\\.[0-9]+)?(?:px|%|mm|cm|in|pt))){0,3}");
	private static final String DOCUMENT_TEMPLATE = """
		<!DOCTYPE html>
		<html xmlns="http://www.w3.org/1999/xhtml" lang="ko">
		<head>
		<meta charset="UTF-8" />
		<title>Markdown Report</title>
		<style>
		@page { size: A4; margin: 20mm 18mm 22mm; @bottom-center {
		  content: "Page " counter(page) " / " counter(pages); font-size: 9px; color: #64748b;
		} }
		body { font-family: "Pretender"; color: #1e293b; font-size: 11pt; line-height: 1.65;
		  word-wrap: break-word; }
		h1 { color: #0f172a; font-size: 25pt; line-height: 1.3; border-bottom: 2px solid #2563eb;
		  padding-bottom: 8px; margin: 0 0 22px; page-break-after: avoid; }
		h2 { color: #1e3a8a; font-size: 18pt; line-height: 1.35; margin: 28px 0 12px;
		  page-break-after: avoid; }
		h3 { color: #334155; font-size: 14pt; line-height: 1.4; margin: 22px 0 10px;
		  page-break-after: avoid; }
		h2 + *, h3 + * { page-break-before: avoid; }
		h4 { color: #334155; font-size: 12pt; line-height: 1.4; margin: 18px 0 8px;
		  page-break-after: avoid; }
		h5 { color: #475569; font-size: 11pt; line-height: 1.4; margin: 16px 0 8px;
		  page-break-after: avoid; }
		h6 { color: #475569; font-size: 10pt; line-height: 1.4; margin: 14px 0 6px;
		  page-break-after: avoid; }
		.markdown-page-break { display: block; height: 0; margin: 0; padding: 0;
		  page-break-before: always; }
		body > .markdown-page-break:first-child { page-break-before: auto; }
		.tomas-report-logo { page-break-after: avoid; }
		.tomas-report-logo + h1 { page-break-before: avoid; }
		p { margin: 0 0 12px; page-break-inside: auto; orphans: 3; widows: 3; }
		a { color: #2563eb; text-decoration: none; }
		.markdown-text-red { color: #dc2626; }
		.markdown-text-blue { color: #2563eb; }
		blockquote { margin: 16px 0; padding: 10px 16px; color: #475569;
		  background: #f8fafc; border-left: 4px solid #60a5fa; page-break-inside: auto; }
		code { font-family: monospace; background: #f1f5f9; padding: 2px 4px; }
		pre { background: #0f172a; color: #e2e8f0; padding: 14px; white-space: pre-wrap;
		  word-wrap: break-word; page-break-inside: auto; }
		pre code { background: transparent; padding: 0; }
		table { width: 100%; border-collapse: collapse; margin: 16px 0; font-size: 9pt;
		  -fs-table-paginate: paginate; }
		tr { page-break-inside: auto; }
		th { background: #e2e8f0; color: #0f172a; }
		th, td { border: 1px solid #cbd5e1; padding: 6px 7px; text-align: left;
		  word-wrap: break-word; }
		th[align="left"], td[align="left"] { text-align: left; }
		th[align="center"], td[align="center"] { text-align: center; }
		th[align="right"], td[align="right"] { text-align: right; }
		ul, ol { margin: 8px 0 14px; padding-left: 24px; page-break-inside: auto; }
		li { page-break-inside: auto; orphans: 2; widows: 2; }
		hr { border: 0; border-top: 1px solid #cbd5e1; margin: 24px 0; }
		img { display: block; max-width: 100%; max-height: 220mm; height: auto; margin: 16px 0; }
		</style>
		</head>
		<body><!--MARKDOWN_BODY--></body>
		</html>
		""";

	private final Path markdownStorageDirectory;
	private final Path pdfStorageDirectory;
	private final byte[] fontBytes;
	private final Map<String, String> embeddedImageDataUris;
	private final HtmlRenderer htmlRenderer;

	/**
	 * PDF 저장 경로, Markdown 저장 경로, 한글 폰트와 리포트 로고를 구성합니다.
	 *
	 * @param markdownStoragePath Markdown 문서 저장 경로
	 * @param pdfStoragePath PDF 문서 저장 경로
	 * @param fontResource PDF에 포함할 한글 폰트 리소스
	 * @param tomasLogoResource PDF에 포함할 TOMAS 로고 리소스
	 * @param tossKrSecuritiesLogoResource PDF에 포함할 토스증권 한글로고 리소스
	 * @param tossEnSecuritiesLogoResource PDF에 포함할 토스증권 영어로고 리소스
	 */
	public PdfConfig(
		@Value("${reporting.markdown.storage-path:reports/markdown}") final String markdownStoragePath,
		@Value("${reporting.pdf.storage-path:reports/pdf}") final String pdfStoragePath,
		@Value("classpath:fonts/Pretendard-Regular.ttf") final Resource fontResource,
		@Value("classpath:img/logo-tomas.png") final Resource tomasLogoResource,
		@Value("classpath:img/logo-kr-toss-securities.png") final Resource tossKrSecuritiesLogoResource,
		@Value("classpath:img/logo-en-toss-securities.png") final Resource tossEnSecuritiesLogoResource
	) {
		this.markdownStorageDirectory = toPath(markdownStoragePath);
		this.pdfStorageDirectory = toPath(pdfStoragePath);
		this.fontBytes = loadFont(fontResource);
		this.embeddedImageDataUris = Map.of(
			Objects.requireNonNull(tomasLogoResource.getFilename()), toImageDataUri(tomasLogoResource),
			Objects.requireNonNull(tossKrSecuritiesLogoResource.getFilename()), toImageDataUri(tossKrSecuritiesLogoResource),
			Objects.requireNonNull(tossEnSecuritiesLogoResource.getFilename()), toImageDataUri(tossEnSecuritiesLogoResource));
		this.htmlRenderer = createHtmlRenderer();
	}

	/**
	 * 설정 문자열을 정규화된 절대 경로로 변환합니다.
	 *
	 * @param storagePath 저장 경로 설정
	 * @return 정규화된 절대 경로
	 * @throws ReportingException 저장 경로 설정이 올바르지 않은 경우
	 */
	private static Path toPath(final String storagePath) {
		try {
			return Path.of(storagePath).toAbsolutePath().normalize();
		} catch (final RuntimeException exception) {
			throw new ReportingException(PDF_CONFIGURATION_INVALID, exception);
		}
	}

	/**
	 * Spring 리소스에서 PDF용 폰트를 읽습니다.
	 *
	 * @param fontResource 폰트 리소스
	 * @return 폰트 바이트
	 * @throws ReportingException 폰트 리소스를 읽지 못한 경우
	 */
	private static byte[] loadFont(final Resource fontResource) {
		try {
			return fontResource.getContentAsByteArray();
		} catch (final IOException | RuntimeException exception) {
			throw new ReportingException(PDF_FONT_RESOURCE_NOT_FOUND, exception);
		}
	}

	/** 클래스패스에서 토스증권 로고를 읽습니다. */
	private static byte[] loadLogo(final Resource logoResource) {
		try {
			return logoResource.getContentAsByteArray();
		} catch (final IOException | RuntimeException exception) {
			throw new ReportingException(PDF_IMAGE_RESOURCE_NOT_FOUND, exception);
		}
	}

	/** 클래스패스 이미지 리소스를 PNG 데이터 URI로 변환합니다. */
	private static String toImageDataUri(final Resource imageResource) {
		return PNG_DATA_URI_PREFIX + Base64.getEncoder().encodeToString(loadLogo(imageResource));
	}

	/** 임베디드 이미지와 Markdown 이미지 옵션을 적용하는 HTML 렌더러를 생성합니다. */
	private HtmlRenderer createHtmlRenderer() {
		return HtmlRenderer.builder()
			.extensions(EXTENSIONS)
			.escapeHtml(true)
			.sanitizeUrls(true)
			.attributeProviderFactory(context -> (node, tagName, attributes) -> {
				if (node instanceof Link link && applyLinkSemantics(link, attributes)) {
					return;
				}
				if (!(node instanceof Image image)) {
					return;
				}
				final String dataUri = embeddedImageDataUris.get(image.getDestination());
				if (dataUri != null) {
					attributes.put("src", dataUri);
				}
				if (TomasMarkdownLogo.PATH.equals(image.getDestination())) {
					attributes.put("class", "tomas-report-logo");
				}
				final Map<String, String> options = toImageOptions(image.getTitle());
				if (!options.isEmpty()) {
					final Map<String, String> styles = options.entrySet().stream()
						.filter(entry -> !"align".equals(entry.getKey()))
						.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
							(previous, replacement) -> replacement, LinkedHashMap::new));
					String style = styles.entrySet().stream()
						.map(entry -> entry.getKey() + ": " + entry.getValue())
						.collect(Collectors.joining("; "));
					if (styles.containsKey("width")) {
						style += "; max-width: " + styles.get("width");
					}
					style += toAlignmentStyle(options.get("align"), style.isEmpty());
					attributes.put("style", style);
					styles.forEach((property, value) -> {
						if (isHtmlImageDimension(property, value)) {
							attributes.put(property, value.endsWith("px")
								? value.substring(0, value.length() - 2) : value);
						}
					});
					attributes.remove("title");
				}
			})
			.build();
	}

	private static boolean isHtmlImageDimension(final String property, final String value) {
		return ("width".equals(property) || "height".equals(property))
			&& (value.endsWith("px") || value.endsWith("%"));
	}

	/** 내부 링크 목적지를 문자 색상 또는 페이지 나눔 의미로 변환합니다. */
	private static boolean applyLinkSemantics(final Link link, final Map<String, String> attributes) {
		if (MarkdownPageBreak.DESTINATION.equals(link.getDestination())) {
			attributes.remove("href");
			attributes.remove("rel");
			attributes.put("class", "markdown-page-break-marker");
			return true;
		}
		return applyTextColor(link, attributes);
	}

	/** 색상용 Markdown 인라인을 링크가 아닌 CSS 문자 스타일로 변환합니다. */
	private static boolean applyTextColor(final Link link, final Map<String, String> attributes) {
		for (MarkdownTextColor color : MarkdownTextColor.values()) {
			if (color.destination().equals(link.getDestination())) {
				attributes.remove("href");
				attributes.remove("rel");
				attributes.put("class", color.cssClass());
				return true;
			}
		}
		return false;
	}

	/** Markdown 이미지 title에 선언된 크기와 여백 옵션을 CSS 스타일로 변환합니다. */
	private static Map<String, String> toImageOptions(final String imageTitle) {
		if (imageTitle == null || imageTitle.isBlank()) {
			return Map.of();
		}
		return Arrays.stream(imageTitle.split(";"))
			.map(String::trim)
			.map(option -> option.split("=", 2))
			.filter(parts -> parts.length == 2 && IMAGE_OPTIONS.contains(parts[0]))
			.filter(parts -> isValidImageOption(parts[0], parts[1].trim()))
			.filter(parts -> !"auto".equals(parts[1].trim()))
			.collect(Collectors.toMap(parts -> parts[0], parts -> parts[1].trim(),
				(previous, replacement) -> replacement, LinkedHashMap::new));
	}

	/** 허용한 이미지 속성과 CSS 길이 값인지 검증합니다. */
	private static boolean isValidImageOption(final String property, final String value) {
		if ("align".equals(property)) {
			return IMAGE_ALIGNMENTS.contains(value);
		}
		return "margin".equals(property) || "padding".equals(property)
			? IMAGE_MARGIN_PATTERN.matcher(value).matches()
			: IMAGE_SIZE_PATTERN.matcher(value).matches();
	}

	/** 이미지 정렬 옵션을 block 이미지용 좌우 margin 스타일로 변환합니다. */
	private static String toAlignmentStyle(final String alignment, final boolean firstStyle) {
		if (alignment == null) {
			return "";
		}
		final String separator = firstStyle ? "" : "; ";
		return separator + IMAGE_ALIGNMENT_STYLES.get(alignment);
	}

	/**
	 * Markdown을 PDF 렌더링용 XHTML 문서로 변환합니다.
	 *
	 * @param markdown Markdown 문서 내용
	 * @return PDF 렌더링용 XHTML
	 */
	public String toHtml(final String markdown) {
		if (markdown == null) {
			throw new ReportingException(MARKDOWN_CONTENT_REQUIRED);
		}
		final String body = htmlRenderer.render(PARSER.parse(markdown))
			.replace("<p><a class=\"markdown-page-break-marker\">\u200B</a></p>",
				"<div class=\"markdown-page-break\"></div>");
		return DOCUMENT_TEMPLATE.replace("<!--MARKDOWN_BODY-->", body);
	}

	/**
	 * 클래스패스에서 삽입한 PNG 데이터 외에는 외부 리소스 접근이 차단된 PDF 렌더러를 구성합니다.
	 *
	 * @param html 렌더링할 XHTML
	 * @param output PDF 출력 스트림
	 * @return 설정된 PDF 렌더러
	 */
	public PdfRendererBuilder createRenderer(final String html, final OutputStream output) {
		final PdfRendererBuilder builder = new PdfRendererBuilder();
		builder.withHtmlContent(html, markdownStorageDirectory.toUri().toString());
		builder.useFont(() -> new ByteArrayInputStream(fontBytes), "Pretender", 400, NORMAL, false);
		builder.useExternalResourceAccessControl(this::canAccessExternalResource, RUN_BEFORE_RESOLVING_URI);
		builder.withProducer("TOMAS Reporting");
		builder.toStream(output);
		return builder;
	}

	/** 애플리케이션이 삽입한 PNG 데이터 URI만 이미지 리소스로 허용합니다. */
	boolean canAccessExternalResource(final String uri, final ExternalResourceType type) {
		return uri.startsWith(PNG_DATA_URI_PREFIX);
	}
}
