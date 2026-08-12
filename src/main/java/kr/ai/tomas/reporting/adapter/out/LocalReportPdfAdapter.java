package kr.ai.tomas.reporting.adapter.out;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.reporting.adapter.out.config.PdfConfig;
import kr.ai.tomas.reporting.application.port.out.ReportPdfPort;
import kr.ai.tomas.reporting.domain.ReportId;
import kr.ai.tomas.reporting.domain.ReportPdfDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.RequiredArgsConstructor;

/** 로컬 PDF 저장소에서 이메일 첨부용 리포트 문서를 조회하는 Out Adapter입니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class LocalReportPdfAdapter implements ReportPdfPort {
	private final PdfConfig pdfConfig;

	/**
	 * 리포트 ID에 대응하는 PDF 파일을 조회하고 허용 크기 안에서 읽습니다.
	 *
	 * @param reportId 조회할 리포트 식별자
	 * @return 이메일 첨부용 PDF 문서 또는 빈 값
	 * @throws ReportingException 파일 크기 확인이나 읽기에 실패한 경우
	 */
	@Override
	public Optional<ReportPdfDocument> findByReportId(final ReportId reportId) {
		final Path pdfFile = pdfConfig.getPdfStorageDirectory().resolve(reportId.toPdfFileName());
		if (!Files.isRegularFile(pdfFile)) {
			return Optional.empty();
		}
		try {
			if (Files.size(pdfFile) > ReportPdfDocument.MAX_CONTENT_SIZE_BYTES) {
				throw new ReportingException(REPORT_PDF_SIZE_EXCEEDED);
			}
			return Optional.of(ReportPdfDocument.builder()
				.reportId(reportId)
				.fileName(reportId.toPdfFileName())
				.contentType(ReportPdfDocument.PDF_CONTENT_TYPE)
				.content(read(pdfFile))
				.build());
		} catch (final IOException exception) {
			throw new ReportingException(REPORT_PDF_READ_FAILED, exception);
		}
	}

	/** 테스트 가능한 파일 경계를 통해 PDF 내용을 읽습니다. */
	byte[] read(final Path pdfFile) throws IOException {
		return Files.readAllBytes(pdfFile);
	}
}
