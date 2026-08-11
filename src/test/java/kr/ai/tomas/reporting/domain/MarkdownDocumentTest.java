package kr.ai.tomas.reporting.domain;

import static org.assertj.core.api.Assertions.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownDocumentTest {
	/**
	 * 유효한 파일명과 내용으로 Markdown 문서를 생성하는지 검증합니다.
	 */
	@Test
	void 유효한_파일명과_내용이면_Markdown_문서를_생성한다() {
		/* given */
		final String fileName = " market-report.md ";
		final String content = "# 시장 분석 리포트";
		log.info("Testing Markdown document creation. fileName={}, contentLength={}",
			fileName.trim(), content.length());

		/* when */
		final MarkdownDocument document = new MarkdownDocument(fileName, content);

		/* then */
		assertThat(document.fileName()).isEqualTo("market-report.md");
		assertThat(document.content()).isEqualTo(content);
		log.info("Markdown document created. fileName={}, contentLength={}",
			document.fileName(), document.content().length());
	}

	/**
	 * 경로를 포함한 파일명으로 Markdown 문서를 생성할 수 없는지 검증합니다.
	 */
	@Test
	void 경로를_포함한_파일명이면_예외가_발생한다() {
		/* given */
		final String fileName = "../market-report.md";
		log.info("Testing invalid Markdown file name. fileName={}", fileName);

		/* when & then */
		assertThatThrownBy(() -> new MarkdownDocument(fileName, "# 리포트"))
			.isInstanceOf(ReportingException.class)
			.hasMessage(INVALID_MARKDOWN_FILE_NAME.getMessage())
			.hasFieldOrPropertyWithValue("code", INVALID_MARKDOWN_FILE_NAME.getCode());
	}

	/**
	 * 파일명이 없으면 Reporting 오류로 변환하는지 검증합니다.
	 */
	@Test
	void 파일명이_없으면_ReportingException이_발생한다() {
		/* given */
		log.info("Testing missing Markdown file name.");

		/* when & then */
		assertThatThrownBy(() -> new MarkdownDocument(null, "# 리포트"))
			.isInstanceOf(ReportingException.class)
			.hasMessage(MARKDOWN_FILE_NAME_REQUIRED.getMessage())
			.hasFieldOrPropertyWithValue("code", MARKDOWN_FILE_NAME_REQUIRED.getCode());
	}

	/**
	 * 내용이 비어 있는 Markdown 문서를 생성할 수 없는지 검증합니다.
	 */
	@Test
	void 문서_내용이_비어_있으면_예외가_발생한다() {
		/* given */
		final String content = " ";
		log.info("Testing blank Markdown content. contentLength={}", content.length());

		/* when & then */
		assertThatThrownBy(() -> new MarkdownDocument("market-report.md", content))
			.isInstanceOf(ReportingException.class)
			.hasMessage(MARKDOWN_CONTENT_EMPTY.getMessage())
			.hasFieldOrPropertyWithValue("code", MARKDOWN_CONTENT_EMPTY.getCode());
	}

	/**
	 * 문서 내용이 없으면 Reporting 오류로 변환하는지 검증합니다.
	 */
	@Test
	void 문서_내용이_없으면_ReportingException이_발생한다() {
		/* given */
		log.info("Testing missing Markdown content.");

		/* when & then */
		assertThatThrownBy(() -> new MarkdownDocument("market-report.md", null))
			.isInstanceOf(ReportingException.class)
			.hasMessage(MARKDOWN_CONTENT_REQUIRED.getMessage())
			.hasFieldOrPropertyWithValue("code", MARKDOWN_CONTENT_REQUIRED.getCode());
	}
}
