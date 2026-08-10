package kr.ai.tomas.reporting.adapter.out.file;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.springframework.beans.factory.annotation.Value;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.reporting.application.port.out.MarkdownDocumentPort;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Adapter(type = AdapterType.OUT)
public class LocalMarkdownDocumentAdapter implements MarkdownDocumentPort {
	private final Path storageDirectory;

	/**
	 * 설정된 로컬 Markdown 저장 경로로 어댑터를 생성합니다.
	 *
	 * @param storagePath Markdown 문서 저장 경로
	 * @throws ReportingException 저장 경로 설정이 올바르지 않은 경우
	 */
	public LocalMarkdownDocumentAdapter(
		@Value("${reporting.markdown.storage-path:reports/markdown}") final String storagePath
	) {
		try {
			this.storageDirectory = Path.of(storagePath).toAbsolutePath().normalize();
		} catch (final RuntimeException exception) {
			throw new ReportingException(MARKDOWN_STORAGE_CONFIGURATION_INVALID, exception);
		}
	}

	/**
	 * Markdown 문서를 UTF-8 파일로 저장합니다.
	 *
	 * @param document 저장할 Markdown 문서
	 * @return 저장된 문서 정보
	 * @throws ReportingException 파일 저장에 실패한 경우
	 */
	@Override
	public SavedMarkdownDocument save(final MarkdownDocument document) {
		final Path target = storageDirectory.resolve(document.fileName());
		try {
			Files.createDirectories(storageDirectory);
			Files.writeString(
				target
				, document.content()
				, StandardCharsets.UTF_8
				, StandardOpenOption.CREATE
				, StandardOpenOption.TRUNCATE_EXISTING);
			final long sizeInBytes = Files.size(target);
			log.info("Markdown document saved. fileName={}, sizeInBytes={}", document.fileName(), sizeInBytes);
			return new SavedMarkdownDocument(document.fileName(), sizeInBytes);
		} catch (final IOException exception) {
			throw new ReportingException(MARKDOWN_DOCUMENT_STORAGE_FAILED, exception);
		}
	}
}
