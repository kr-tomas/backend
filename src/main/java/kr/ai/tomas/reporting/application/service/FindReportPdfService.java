package kr.ai.tomas.reporting.application.service;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.reporting.application.command.FindReportPdfCommand;
import kr.ai.tomas.reporting.application.port.in.FindReportPdfUseCase;
import kr.ai.tomas.reporting.application.port.out.ReportPdfPort;
import kr.ai.tomas.reporting.application.result.ReportPdfResult;
import kr.ai.tomas.reporting.domain.ReportId;
import kr.ai.tomas.reporting.domain.ReportPdfDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.RequiredArgsConstructor;

/** 리포트 ID를 검증하고 저장소에서 PDF를 조회하는 Application Service입니다. */
@UseCase
@RequiredArgsConstructor
public class FindReportPdfService implements FindReportPdfUseCase {
	private final ReportPdfPort reportPdfPort;

	/**
	 * 리포트 PDF를 조회하고 Application Result로 반환합니다.
	 *
	 * @param command 리포트 PDF 조회 명령
	 * @return 조회한 PDF 문서
	 * @throws ReportingException 리포트 PDF가 존재하지 않는 경우
	 */
	@Override
	public ReportPdfResult findReportPdf(final FindReportPdfCommand command) {
		final ReportId reportId = command.toReportId();
		final ReportPdfDocument document = reportPdfPort.findByReportId(reportId)
			.orElseThrow(() -> new ReportingException(REPORT_PDF_NOT_FOUND));
		return ReportPdfResult.from(document);
	}
}
