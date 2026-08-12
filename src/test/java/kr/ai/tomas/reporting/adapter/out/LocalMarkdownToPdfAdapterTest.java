package kr.ai.tomas.reporting.adapter.out;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;

import kr.ai.tomas.reporting.adapter.out.config.PdfConfig;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class LocalMarkdownToPdfAdapterTest {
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
	 * 테스트용 Markdown-PDF 변환 어댑터를 생성합니다.
	 *
	 * @param markdownDirectory Markdown 저장 경로
	 * @param pdfDirectory PDF 저장 경로
	 * @return 로컬 Markdown-PDF 변환 어댑터
	 */
	private static LocalMarkdownToPdfAdapter createAdapter(
		final Path markdownDirectory,
		final Path pdfDirectory
	) {
		final PdfConfig config = new PdfConfig(
			markdownDirectory.toString(), pdfDirectory.toString(), FONT_RESOURCE,
			TOMAS_LOGO_RESOURCE, KR_LOGO_RESOURCE, EN_LOGO_RESOURCE);
		return new LocalMarkdownToPdfAdapter(config);
	}

	/**
	 * 저장된 Markdown 문서를 한글과 표가 포함된 PDF로 변환하는지 검증합니다.
	 *
	 * @throws IOException 테스트 문서 생성 또는 PDF 검증에 실패한 경우
	 */
	@Test
	void 저장된_Markdown_문서를_PDF로_변환한다() throws IOException {
		/* given */
		final Path markdownDirectory = Files.createDirectories(tempDirectory.resolve("markdown"));
		final Path pdfDirectory = tempDirectory.resolve("pdf");
		final String markdown = """
			# 시장 분석 리포트
			
			오늘의 시장 상태를 정리합니다.
			
			| 지표 | 값 |
			| --- | ---: |
			| 기준금리 | 3.63% |
			
			> 외부 이미지 요청은 차단됩니다.
			
			![토스증권](logo-en-toss-securities.png)
			
			![외부 이미지](https://example.com/chart.png)
			""";
		Files.writeString(markdownDirectory.resolve("market-report.md"), markdown,
			StandardCharsets.UTF_8);
		final LocalMarkdownToPdfAdapter adapter = createAdapter(markdownDirectory, pdfDirectory);
		log.info("Testing local Markdown to PDF conversion. markdownFileName={}", "market-report.md");

		/* when */
		final SavedPdfDocument result = adapter.convert(new MarkdownFileName("market-report.md"));

		/* then */
		final Path pdfFile = pdfDirectory.resolve(result.fileName());
		assertThat(pdfFile).exists();
		assertThat(result.fileName()).isEqualTo("market-report.pdf");
		assertThat(result.sizeInBytes()).isEqualTo(Files.size(pdfFile)).isPositive();
		assertThat(adapter.find(new MarkdownFileName("market-report.md"))).contains(result);
		assertThat(adapter.find(new MarkdownFileName("missing.md"))).isEmpty();
		try (PDDocument document = Loader.loadPDF(pdfFile.toFile())) {
			final String text = new PDFTextStripper().getText(document);
			assertThat(document.getNumberOfPages()).isPositive();
			assertThat(text).contains("시장 분석 리포트", "기준금리", "3.63%");
			assertThat(document.getPage(0).getResources().getXObjectNames()).isNotEmpty();
		}
		log.info("Local PDF conversion result. pdfFileName={}, sizeInBytes={}",
			result.fileName(), result.sizeInBytes());
	}

	@Test
	void H2의_매우_긴_콘텐츠를_여러_A4_페이지로_분할한다() throws IOException {
		final Path markdownDirectory = Files.createDirectories(tempDirectory.resolve("long-markdown"));
		final Path pdfDirectory = tempDirectory.resolve("long-pdf");
		final String longParagraph = ("매우 긴 분석 문단이 페이지 높이를 초과하더라도 안전하게 다음 페이지로 "
			+ "분할되어야 합니다. 긴문자열도자동으로줄바꿈되어야합니다. ").repeat(900);
		final String markdown = "## 장기 시장 분석\n\n" + longParagraph;
		Files.writeString(markdownDirectory.resolve("long-report.md"), markdown, StandardCharsets.UTF_8);
		final LocalMarkdownToPdfAdapter adapter = createAdapter(markdownDirectory, pdfDirectory);

		final SavedPdfDocument result = adapter.convert(new MarkdownFileName("long-report.md"));
		final Path sampleDirectory = Files.createDirectories(
			Path.of("build", "reports", "samples").toAbsolutePath());
		final Path samplePdf = sampleDirectory.resolve("long-h2-a4-pagination-sample.pdf");
		Files.copy(pdfDirectory.resolve(result.fileName()), samplePdf,
			java.nio.file.StandardCopyOption.REPLACE_EXISTING);

		try (PDDocument document = Loader.loadPDF(pdfDirectory.resolve(result.fileName()).toFile())) {
			assertThat(document.getNumberOfPages()).isGreaterThan(1);
			assertThat(new PDFTextStripper().getText(document)).contains("장기 시장 분석", "안전하게 다음 페이지로");
			log.info("Long H2 content split across A4 pages. pageCount={}", document.getNumberOfPages());
		}
		assertThat(samplePdf).exists().isNotEmptyFile();
	}

	/**
	 * 변환할 Markdown 문서가 없으면 찾을 수 없음 예외가 발생하는지 검증합니다.
	 */
	@Test
	void Markdown_문서가_없으면_예외가_발생한다() {
		/* given */
		final LocalMarkdownToPdfAdapter adapter = createAdapter(
			tempDirectory.resolve("markdown"), tempDirectory.resolve("pdf"));
		final MarkdownFileName fileName = new MarkdownFileName("missing.md");
		log.info("Testing missing Markdown conversion. markdownFileName={}", fileName.value());

		/* when & then */
		assertThatThrownBy(() -> adapter.convert(fileName))
			.isInstanceOf(ReportingException.class)
			.hasMessage(MARKDOWN_DOCUMENT_NOT_FOUND.getMessage())
			.hasFieldOrPropertyWithValue("code", MARKDOWN_DOCUMENT_NOT_FOUND.getCode());
	}

	/**
	 * PDF 저장 경로를 만들 수 없으면 변환 예외가 발생하는지 검증합니다.
	 *
	 * @throws IOException 실패 조건을 위한 파일을 만들지 못한 경우
	 */
	@Test
	void PDF_저장_경로를_만들_수_없으면_변환_예외가_발생한다() throws IOException {
		/* given */
		final Path markdownDirectory = Files.createDirectories(tempDirectory.resolve("markdown"));
		Files.writeString(markdownDirectory.resolve("market-report.md"), "# 리포트");
		final Path fileStoragePath = Files.writeString(tempDirectory.resolve("not-directory"), "file");
		final LocalMarkdownToPdfAdapter adapter = createAdapter(markdownDirectory, fileStoragePath);
		log.info("Testing local PDF storage failure. markdownFileName={}", "market-report.md");

		/* when & then */
		assertThatThrownBy(() -> adapter.convert(new MarkdownFileName("market-report.md")))
			.isInstanceOf(ReportingException.class)
			.hasMessage(PDF_CONVERSION_FAILED.getMessage())
			.hasFieldOrPropertyWithValue("code", PDF_CONVERSION_FAILED.getCode())
			.hasCauseInstanceOf(IOException.class);
	}
}
