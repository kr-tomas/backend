package kr.ai.tomas.reporting.adapter.out.file.config;

import static org.assertj.core.api.Assertions.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarkdownConfigTest {
	@TempDir
	Path tempDirectory;

	/**
	 * Markdown 저장 경로를 정규화된 절대 경로로 구성하는지 검증합니다.
	 */
	@Test
	void Markdown_저장_경로를_절대_경로로_구성한다() {
		/* given */
		final Path storagePath = tempDirectory.resolve("markdown");
		log.info("Testing Markdown storage configuration. storagePath={}", storagePath);

		/* when */
		final MarkdownConfig config = new MarkdownConfig(storagePath.toString());

		/* then */
		assertThat(config.getStorageDirectory()).isEqualTo(storagePath.toAbsolutePath().normalize());
	}

	/**
	 * Markdown 저장 경로 설정이 없으면 Reporting 오류로 변환하는지 검증합니다.
	 */
	@Test
	void Markdown_저장_경로가_없으면_ReportingException이_발생한다() {
		/* given */
		log.info("Testing invalid Markdown storage configuration.");

		/* when & then */
		assertThatThrownBy(() -> new MarkdownConfig(null))
			.isInstanceOf(ReportingException.class)
			.hasMessage(MARKDOWN_STORAGE_CONFIGURATION_INVALID.getMessage())
			.hasFieldOrPropertyWithValue("code", MARKDOWN_STORAGE_CONFIGURATION_INVALID.getCode())
			.hasCauseInstanceOf(NullPointerException.class);
	}
}
