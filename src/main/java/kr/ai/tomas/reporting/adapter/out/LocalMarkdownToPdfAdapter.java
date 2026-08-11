package kr.ai.tomas.reporting.adapter.out;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.reporting.adapter.out.config.PdfConfig;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class LocalMarkdownToPdfAdapter implements MarkdownToPdfPort {
	private final PdfConfig pdfConfig;

	/**
	 * 로컬 Markdown 문서를 A4 PDF로 변환하여 저장합니다.
	 *
	 * @param markdownFileName 변환할 Markdown 파일명
	 * @return 저장된 PDF 문서 정보
	 * @throws ReportingException Markdown 문서가 없거나 PDF 변환 및 저장에 실패한 경우
	 */
	@Override
	public SavedPdfDocument convert(final MarkdownFileName markdownFileName) {
		final Path markdownFile = pdfConfig.getMarkdownStorageDirectory()
			.resolve(markdownFileName.value());
		if (!Files.isRegularFile(markdownFile)) {
			throw new ReportingException(MARKDOWN_DOCUMENT_NOT_FOUND);
		}

		final String pdfFileName = markdownFileName.toPdfFileName();
		final Path pdfFile = pdfConfig.getPdfStorageDirectory().resolve(pdfFileName);
		try {
			final String markdown = Files.readString(markdownFile, StandardCharsets.UTF_8);
			Files.createDirectories(pdfConfig.getPdfStorageDirectory());
			renderPdf(pdfConfig.toHtml(markdown), pdfFile);
			final long sizeInBytes = Files.size(pdfFile);
			return new SavedPdfDocument(pdfFileName, sizeInBytes);
		} catch (final IOException exception) {
			throw new ReportingException(PDF_CONVERSION_FAILED, exception);
		}
	}

	@Override
	public Optional<SavedPdfDocument> find(final MarkdownFileName markdownFileName) {
		final String pdfFileName = markdownFileName.toPdfFileName();
		final Path pdfFile = pdfConfig.getPdfStorageDirectory().resolve(pdfFileName);
		if (!Files.isRegularFile(pdfFile)) {
			return Optional.empty();
		}
		return Optional.of(new SavedPdfDocument(pdfFileName, pdfFile.toFile().length()));
	}

	/**
	 * XHTML 문서를 외부 리소스 접근 없이 PDF 파일로 렌더링합니다.
	 *
	 * @param html PDF로 렌더링할 XHTML
	 * @param pdfFile PDF 저장 경로
	 * @throws IOException PDF 렌더링 또는 저장에 실패한 경우
	 */
	private void renderPdf(final String html, final Path pdfFile) throws IOException {
		try (OutputStream output = Files.newOutputStream(pdfFile,
			StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
			pdfConfig.createRenderer(html, output).run();
		}
	}
}
