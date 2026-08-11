package kr.ai.tomas.reporting.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.reporting.application.command.ConvertMarkdownToPdfCommand;
import kr.ai.tomas.reporting.application.port.in.ConvertMarkdownToPdfUseCase;
import kr.ai.tomas.reporting.application.result.PdfDocumentResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class PdfDocumentControllerTest {
	/**
	 * PDF 변환 요청에 HTTP 201과 저장 결과를 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	void Markdown_문서를_PDF로_변환하고_HTTP_201을_반환한다() throws Exception {
		/* given */
		final ConvertMarkdownToPdfUseCase useCase = mock(ConvertMarkdownToPdfUseCase.class);
		when(useCase.convertMarkdownToPdf(any(ConvertMarkdownToPdfCommand.class)))
			.thenReturn(new PdfDocumentResult("market-report.pdf", 4096L));
		final String requestBody = """
			{
			  "markdownFileName": "market-report.md"
			}
			""";
		log.info("Testing PDF document API. markdownFileName={}", "market-report.md");

		/* when & then */
		MockMvcBuilders.standaloneSetup(new PdfDocumentController(useCase)).build()
			.perform(post("/api/v1/reporting/pdf-documents")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.fileName").value("market-report.pdf"))
			.andExpect(jsonPath("$.sizeInBytes").value(4096));
		verify(useCase).convertMarkdownToPdf(argThat(command ->
			command.markdownFileName().equals("market-report.md")));
		log.info("PDF document API response verified. status={}, pdfFileName={}, sizeInBytes={}",
			201, "market-report.pdf", 4096);
	}

	/**
	 * 경로를 포함한 Markdown 파일명에 HTTP 400을 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	void 경로를_포함한_Markdown_파일명이면_HTTP_400을_반환한다() throws Exception {
		/* given */
		final ConvertMarkdownToPdfUseCase useCase = mock(ConvertMarkdownToPdfUseCase.class);
		final String requestBody = """
			{
			  "markdownFileName": "../market-report.md"
			}
			""";
		log.info("Testing invalid PDF document API request. markdownFileName={}",
			"../market-report.md");

		/* when & then */
		MockMvcBuilders.standaloneSetup(new PdfDocumentController(useCase)).build()
			.perform(post("/api/v1/reporting/pdf-documents")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isBadRequest());
		verifyNoInteractions(useCase);
	}
}
