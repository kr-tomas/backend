package kr.ai.tomas.reporting.adapter.out.pdf.config;

import static com.openhtmltopdf.outputdevice.helper.ExternalResourceControlPriority.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.List;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.Getter;

@Getter
@Configuration
public class PdfConfig {
	private static final List<Extension> EXTENSIONS = List.of(TablesExtension.create());
	private static final Parser PARSER = Parser.builder().extensions(EXTENSIONS).build();
	private static final HtmlRenderer HTML_RENDERER = HtmlRenderer.builder()
		.extensions(EXTENSIONS)
		.escapeHtml(true)
		.sanitizeUrls(true)
		.build();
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
		body { font-family: "Pretendard"; color: #1e293b; font-size: 11pt; line-height: 1.65; }
		h1 { color: #0f172a; font-size: 25pt; border-bottom: 2px solid #2563eb;
		  padding-bottom: 8px; margin: 0 0 22px; }
		h2 { color: #1e3a8a; font-size: 18pt; margin: 28px 0 12px; }
		h3 { color: #334155; font-size: 14pt; margin: 22px 0 10px; }
		p { margin: 0 0 12px; }
		a { color: #2563eb; text-decoration: none; }
		blockquote { margin: 16px 0; padding: 10px 16px; color: #475569;
		  background: #f8fafc; border-left: 4px solid #60a5fa; }
		code { font-family: monospace; background: #f1f5f9; padding: 2px 4px; }
		pre { background: #0f172a; color: #e2e8f0; padding: 14px; white-space: pre-wrap; }
		pre code { background: transparent; padding: 0; }
		table { width: 100%; border-collapse: collapse; margin: 16px 0; -fs-table-paginate: paginate; }
		tr { page-break-inside: avoid; }
		th { background: #e2e8f0; color: #0f172a; }
		th, td { border: 1px solid #cbd5e1; padding: 8px 10px; text-align: left; }
		ul, ol { margin: 8px 0 14px; padding-left: 24px; }
		hr { border: 0; border-top: 1px solid #cbd5e1; margin: 24px 0; }
		img { display: none; }
		</style>
		</head>
		<body><!--MARKDOWN_BODY--></body>
		</html>
		""";

	private final Path markdownStorageDirectory;
	private final Path pdfStorageDirectory;
	private final byte[] fontBytes;

	/**
	 * PDF 저장 경로, Markdown 저장 경로와 한글 폰트를 구성합니다.
	 *
	 * @param markdownStoragePath Markdown 문서 저장 경로
	 * @param pdfStoragePath PDF 문서 저장 경로
	 * @param fontResource PDF에 포함할 한글 폰트 리소스
	 */
	public PdfConfig(
		@Value("${reporting.markdown.storage-path:reports/markdown}") final String markdownStoragePath,
		@Value("${reporting.pdf.storage-path:reports/pdf}") final String pdfStoragePath,
		@Value("classpath:fonts/Pretendard-Regular.ttf") final Resource fontResource
	) {
		this.markdownStorageDirectory = toPath(markdownStoragePath);
		this.pdfStorageDirectory = toPath(pdfStoragePath);
		this.fontBytes = loadFont(fontResource);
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
		final String body = HTML_RENDERER.render(PARSER.parse(markdown));
		return DOCUMENT_TEMPLATE.replace("<!--MARKDOWN_BODY-->", body);
	}

	/**
	 * 외부 리소스 접근이 차단된 PDF 렌더러를 구성합니다.
	 *
	 * @param html 렌더링할 XHTML
	 * @param output PDF 출력 스트림
	 * @return 설정된 PDF 렌더러
	 */
	public PdfRendererBuilder createRenderer(final String html, final OutputStream output) {
		final PdfRendererBuilder builder = new PdfRendererBuilder();
		builder.withHtmlContent(html, markdownStorageDirectory.toUri().toString());
		builder.useFont(() -> new ByteArrayInputStream(fontBytes), "Pretendard");
		builder.useExternalResourceAccessControl((uri, type) -> false, RUN_BEFORE_RESOLVING_URI);
		builder.withProducer("TOMAS Reporting");
		builder.toStream(output);
		return builder;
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
}
