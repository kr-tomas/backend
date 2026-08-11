package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.application.command.CreateMarkdownDocumentCommand;
import kr.ai.tomas.reporting.application.port.out.MarkdownDocumentPort;
import kr.ai.tomas.reporting.application.result.MarkdownDocumentResult;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CreateMarkdownDocumentServiceTest {
	/**
	 * Markdown 문서를 저장하고 애플리케이션 결과로 변환하는지 검증합니다.
	 */
	@Test
	void Markdown_문서를_저장하고_결과를_반환한다() {
		/* given */
		final MarkdownDocumentPort port = mock(MarkdownDocumentPort.class);
		final CreateMarkdownDocumentCommand command =
			new CreateMarkdownDocumentCommand("market-report.md", "# 시장 분석 리포트");
		when(port.save(any(MarkdownDocument.class)))
			.thenReturn(new SavedMarkdownDocument("market-report.md", 26L));
		log.info("Testing Markdown document service. fileName={}", command.fileName());

		/* when */
		final MarkdownDocumentResult result =
			new CreateMarkdownDocumentService(port).createMarkdownDocument(command);

		/* then */
		assertThat(result.fileName()).isEqualTo("market-report.md");
		assertThat(result.sizeInBytes()).isEqualTo(26L);
		verify(port).save(argThat(document -> document.fileName().equals("market-report.md")));
		log.info("Markdown document service result. fileName={}, sizeInBytes={}",
			result.fileName(), result.sizeInBytes());
	}
}
