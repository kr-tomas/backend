package kr.ai.tomas.reporting.adapter.out.file;

import static org.assertj.core.api.Assertions.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.MARKDOWN_DOCUMENT_STORAGE_FAILED;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import kr.ai.tomas.reporting.adapter.out.file.config.MarkdownConfig;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class LocalMarkdownDocumentAdapterTest {
	@TempDir
	Path tempDirectory;

	/**
	 * Markdown 문서를 UTF-8 파일로 저장하고 같은 파일명을 덮어쓰는지 검증합니다.
	 *
	 * @throws IOException 저장된 테스트 파일을 읽지 못한 경우
	 */
	@Test
	void Markdown_문서를_UTF8_파일로_저장한다() throws IOException {
		/* given */
		final Path storageDirectory = tempDirectory.resolve("markdown");
		final LocalMarkdownDocumentAdapter adapter =
			new LocalMarkdownDocumentAdapter(new MarkdownConfig(storageDirectory.toString()));
		final MarkdownDocument initialDocument =
			new MarkdownDocument("market-report.md", "# 이전 리포트");
		final MarkdownDocument document =
			new MarkdownDocument("market-report.md", "# 시장 분석 리포트\n\n저장 결과");
		adapter.save(initialDocument);
		log.info("Testing local Markdown storage. fileName={}, storageDirectory={}",
			document.fileName(), storageDirectory);

		/* when */
		final SavedMarkdownDocument result = adapter.save(document);

		/* then */
		final Path savedFile = storageDirectory.resolve(document.fileName());
		assertThat(savedFile).exists();
		assertThat(Files.readString(savedFile, StandardCharsets.UTF_8)).isEqualTo(document.content());
		assertThat(result.fileName()).isEqualTo(document.fileName());
		assertThat(result.sizeInBytes()).isEqualTo(Files.size(savedFile));
		log.info("Local Markdown storage result. fileName={}, sizeInBytes={}",
			result.fileName(), result.sizeInBytes());
	}

	/**
	 * 저장 경로를 만들 수 없으면 저장 예외로 변환하는지 검증합니다.
	 *
	 * @throws IOException 실패 조건을 위한 파일을 만들지 못한 경우
	 */
	@Test
	void 저장_경로를_만들_수_없으면_저장_예외가_발생한다() throws IOException {
		/* given */
		final Path fileStoragePath = Files.writeString(tempDirectory.resolve("not-directory"), "file");
		final LocalMarkdownDocumentAdapter adapter =
			new LocalMarkdownDocumentAdapter(new MarkdownConfig(fileStoragePath.toString()));
		final MarkdownDocument document = new MarkdownDocument("market-report.md", "# 리포트");
		log.info("Testing local Markdown storage failure. fileName={}", document.fileName());

		/* when & then */
		assertThatThrownBy(() -> adapter.save(document))
			.isInstanceOf(ReportingException.class)
			.hasMessage(MARKDOWN_DOCUMENT_STORAGE_FAILED.getMessage())
			.hasFieldOrPropertyWithValue("code", MARKDOWN_DOCUMENT_STORAGE_FAILED.getCode())
			.hasCauseInstanceOf(IOException.class);
	}
}
