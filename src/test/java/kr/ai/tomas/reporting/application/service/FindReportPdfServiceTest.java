package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.application.command.FindReportPdfCommand;
import kr.ai.tomas.reporting.application.port.out.ReportPdfPort;
import kr.ai.tomas.reporting.domain.ReportId;
import kr.ai.tomas.reporting.domain.ReportPdfDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class FindReportPdfServiceTest {
	private final ReportPdfPort reportPdfPort = mock(ReportPdfPort.class);
	private final FindReportPdfService service = new FindReportPdfService(reportPdfPort);

	/** 리포트 ID로 조회한 PDF를 Application Result로 반환하는지 검증합니다. */
	@Test
	void 리포트_PDF를_조회한다() {
		final String reportIdValue = "20260812-120000-TOSS-1234567890";
		final ReportId reportId = new ReportId(reportIdValue);
		when(reportPdfPort.findByReportId(reportId)).thenReturn(Optional.of(ReportPdfDocument.builder()
			.reportId(reportId)
			.fileName(reportId.toPdfFileName())
			.contentType(ReportPdfDocument.PDF_CONTENT_TYPE)
			.content(new byte[] {1, 2, 3})
			.build()));
		log.info("Testing report PDF UseCase. reportId={}", reportIdValue);

		final var result = service.findReportPdf(new FindReportPdfCommand(reportIdValue));

		assertThat(result.reportId()).isEqualTo(reportIdValue);
		assertThat(result.fileName()).isEqualTo(reportIdValue + ".pdf");
		assertThat(result.contentType()).isEqualTo("application/pdf");
		assertThat(result.content()).containsExactly(1, 2, 3);
		final byte[] returned = result.content();
		returned[0] = 9;
		assertThat(result.content()).containsExactly(1, 2, 3);
	}

	/** 저장된 PDF가 없으면 리포트 예외가 발생하는지 검증합니다. */
	@Test
	void 리포트_PDF가_없으면_예외가_발생한다() {
		final String reportIdValue = "missing-report";
		when(reportPdfPort.findByReportId(new ReportId(reportIdValue))).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.findReportPdf(new FindReportPdfCommand(reportIdValue)))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00025");
	}
}
