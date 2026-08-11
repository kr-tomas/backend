package kr.ai.tomas.reporting.adapter.out;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import kr.ai.tomas.reporting.adapter.out.config.PdfConfig;
import kr.ai.tomas.reporting.domain.ReportId;
import kr.ai.tomas.reporting.domain.ReportPdfDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class LocalReportPdfAdapterTest {
	@TempDir
	private Path storageDirectory;

	/** 거시경제와 증권 계좌 리포트 PDF를 리포트 ID로 조회하는지 검증합니다. */
	@ParameterizedTest
	@ValueSource(strings = {"20260812-macroeconomic-report", "20260812-120000-TOSS-1234567890"})
	void 리포트_ID로_PDF를_조회한다(final String reportIdValue) throws Exception {
		/* given */
		final PdfConfig pdfConfig = mock(PdfConfig.class);
		when(pdfConfig.getPdfStorageDirectory()).thenReturn(storageDirectory);
		Files.write(storageDirectory.resolve(reportIdValue + ".pdf"), new byte[] {1, 2, 3});
		final LocalReportPdfAdapter adapter = new LocalReportPdfAdapter(pdfConfig);
		log.info("Testing local report PDF lookup. reportId={}", reportIdValue);

		/* when */
		final ReportPdfDocument document = adapter.findByReportId(new ReportId(reportIdValue)).orElseThrow();

		/* then */
		assertThat(document.reportId().value()).isEqualTo(reportIdValue);
		assertThat(document.fileName()).isEqualTo(reportIdValue + ".pdf");
		assertThat(document.contentType()).isEqualTo("application/pdf");
		assertThat(document.content()).containsExactly(1, 2, 3);
	}

	/** PDF 파일이 없으면 빈 조회 결과를 반환하는지 검증합니다. */
	@Test
	void PDF가_없으면_빈_결과를_반환한다() {
		final PdfConfig pdfConfig = mock(PdfConfig.class);
		when(pdfConfig.getPdfStorageDirectory()).thenReturn(storageDirectory);
		final LocalReportPdfAdapter adapter = new LocalReportPdfAdapter(pdfConfig);

		assertThat(adapter.findByReportId(new ReportId("missing-report"))).isEmpty();
	}

	/** 최대 크기를 초과한 PDF는 읽지 않는지 검증합니다. */
	@Test
	void PDF가_최대_크기를_초과하면_예외가_발생한다() throws Exception {
		final String reportId = "large-report";
		final PdfConfig pdfConfig = mock(PdfConfig.class);
		when(pdfConfig.getPdfStorageDirectory()).thenReturn(storageDirectory);
		Files.write(storageDirectory.resolve(reportId + ".pdf"),
			new byte[ReportPdfDocument.MAX_CONTENT_SIZE_BYTES + 1]);
		final LocalReportPdfAdapter adapter = new LocalReportPdfAdapter(pdfConfig);

		assertThatThrownBy(() -> adapter.findByReportId(new ReportId(reportId)))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00027");
	}

	/** 파일 읽기 실패를 ReportingException으로 변환하는지 검증합니다. */
	@Test
	void PDF_읽기에_실패하면_예외로_변환한다() throws Exception {
		final String reportId = "unreadable-report";
		final PdfConfig pdfConfig = mock(PdfConfig.class);
		when(pdfConfig.getPdfStorageDirectory()).thenReturn(storageDirectory);
		Files.write(storageDirectory.resolve(reportId + ".pdf"), new byte[] {1});
		final LocalReportPdfAdapter adapter = new FailingLocalReportPdfAdapter(pdfConfig);

		assertThatThrownBy(() -> adapter.findByReportId(new ReportId(reportId)))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00026")
			.hasCauseInstanceOf(IOException.class);
	}

	/** 파일 읽기 실패를 재현하는 테스트 Adapter입니다. */
	private static final class FailingLocalReportPdfAdapter extends LocalReportPdfAdapter {
		/** 테스트 PDF 설정으로 Adapter를 생성합니다. */
		private FailingLocalReportPdfAdapter(final PdfConfig pdfConfig) {
			super(pdfConfig);
		}

		/** 파일 읽기 실패를 발생시킵니다. */
		@Override
		byte[] read(final Path pdfFile) throws IOException {
			throw new IOException("PDF read failed: " + pdfFile.getFileName());
		}
	}
}
