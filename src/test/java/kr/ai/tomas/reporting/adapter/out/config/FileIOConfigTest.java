package kr.ai.tomas.reporting.adapter.out.config;

import static org.assertj.core.api.Assertions.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class FileIOConfigTest {
	@TempDir
	Path tempDirectory;

	/**
	 * FILE 저장 경로를 정규화된 절대 경로로 구성하는지 검증합니다.
	 */
	@Test
	void FILE_저장_경로를_절대_경로로_구성한다() {
		/* given */
		final Path storagePath = tempDirectory.resolve("FILE");
		log.info("Testing FILE storage configuration. storagePath={}", storagePath);

		/* when */
		final FileIOConfig config = new FileIOConfig(storagePath.toString());

		/* then */
		assertThat(config.getStorageDirectory()).isEqualTo(storagePath.toAbsolutePath().normalize());
	}

	/**
	 * FILE 저장 경로 설정이 없으면 Reporting 오류로 변환하는지 검증합니다.
	 */
	@Test
	void FILE_저장_경로가_없으면_ReportingException이_발생한다() {
		/* given */
		log.info("Testing invalid FILE storage configuration.");

		/* when & then */
		assertThatThrownBy(() -> new FileIOConfig(null))
			.isInstanceOf(ReportingException.class)
			.hasMessage(FILE_STORAGE_CONFIGURATION_INVALID.getMessage())
			.hasFieldOrPropertyWithValue("code", FILE_STORAGE_CONFIGURATION_INVALID.getCode())
			.hasCauseInstanceOf(NullPointerException.class);
	}
}
