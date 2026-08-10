package kr.ai.tomas.reporting.adapter.out.file.config;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.Getter;

@Getter
@Configuration
public class MarkdownConfig {
	private final Path storageDirectory;

	/**
	 * Markdown 문서의 로컬 저장 경로를 구성합니다.
	 *
	 * @param storagePath Markdown 문서 저장 경로
	 * @throws ReportingException 저장 경로 설정이 올바르지 않은 경우
	 */
	public MarkdownConfig(
		@Value("${reporting.markdown.storage-path:reports/markdown}") final String storagePath
	) {
		try {
			this.storageDirectory = Path.of(storagePath).toAbsolutePath().normalize();
		} catch (final RuntimeException exception) {
			throw new ReportingException(MARKDOWN_STORAGE_CONFIGURATION_INVALID, exception);
		}
	}
}
