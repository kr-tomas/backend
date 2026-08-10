package kr.ai.tomas.reporting.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.reporting.application.command.CreateMarkdownDocumentCommand;
import kr.ai.tomas.reporting.application.port.in.CreateMarkdownDocumentUseCase;
import kr.ai.tomas.reporting.application.result.MarkdownDocumentResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownDocumentControllerTest {
	/**
	 * Markdown 문서 생성 요청에 HTTP 201과 저장 결과를 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	void Markdown_문서를_생성하고_HTTP_201을_반환한다() throws Exception {
		/* given */
		final CreateMarkdownDocumentUseCase useCase = mock(CreateMarkdownDocumentUseCase.class);
		when(useCase.createMarkdownDocument(any(CreateMarkdownDocumentCommand.class)))
			.thenReturn(new MarkdownDocumentResult("market-report.md", 26L));
		final String requestBody = """
			{
			  "fileName": "market-report.md",
			  "content": "# 시장 분석 리포트"
			}
			""";
		log.info("Testing Markdown document API. fileName={}", "market-report.md");

		/* when & then */
		MockMvcBuilders.standaloneSetup(new MarkdownDocumentController(useCase)).build()
			.perform(post("/api/v1/reporting/markdown-documents")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.fileName").value("market-report.md"))
			.andExpect(jsonPath("$.sizeInBytes").value(26));
		verify(useCase).createMarkdownDocument(argThat(command ->
			command.fileName().equals("market-report.md")));
		log.info("Markdown document API response verified. status={}, fileName={}, sizeInBytes={}",
			201, "market-report.md", 26);
	}

	/**
	 * 경로를 포함한 파일명 요청에 HTTP 400을 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	void 경로를_포함한_파일명이면_HTTP_400을_반환한다() throws Exception {
		/* given */
		final CreateMarkdownDocumentUseCase useCase = mock(CreateMarkdownDocumentUseCase.class);
		final String requestBody = """
			{
			  "fileName": "../market-report.md",
			  "content": "# 시장 분석 리포트"
			}
			""";
		log.info("Testing invalid Markdown document API request. fileName={}", "../market-report.md");

		/* when & then */
		MockMvcBuilders.standaloneSetup(new MarkdownDocumentController(useCase)).build()
			.perform(post("/api/v1/reporting/markdown-documents")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
			.andExpect(status().isBadRequest());
		verifyNoInteractions(useCase);
	}
}
