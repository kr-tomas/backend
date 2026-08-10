package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.application.command.ConvertMarkdownToPdfCommand;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.application.result.PdfDocumentResult;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class ConvertMarkdownToPdfServiceTest {
	/**
	 * 저장된 Markdown 문서를 PDF로 변환하고 결과를 반환하는지 검증합니다.
	 */
	@Test
	void Markdown_문서를_PDF로_변환하고_결과를_반환한다() {
		/* given */
		final MarkdownToPdfPort port = mock(MarkdownToPdfPort.class);
		final ConvertMarkdownToPdfCommand command =
			new ConvertMarkdownToPdfCommand("market-report.md");
		when(port.convert(any(MarkdownFileName.class)))
			.thenReturn(new SavedPdfDocument("market-report.pdf", 4096L));
		log.info("Testing Markdown to PDF service. markdownFileName={}", command.markdownFileName());

		/* when */
		final PdfDocumentResult result =
			new ConvertMarkdownToPdfService(port).convertMarkdownToPdf(command);

		/* then */
		assertThat(result.fileName()).isEqualTo("market-report.pdf");
		assertThat(result.sizeInBytes()).isEqualTo(4096L);
		verify(port).convert(argThat(fileName -> fileName.value().equals("market-report.md")));
		log.info("Markdown to PDF service result. pdfFileName={}, sizeInBytes={}",
			result.fileName(), result.sizeInBytes());
	}
}
