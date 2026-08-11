package kr.ai.tomas.reporting.application.port.in;

import kr.ai.tomas.reporting.application.command.FindReportPdfCommand;
import kr.ai.tomas.reporting.application.result.ReportPdfResult;

/** 리포트 ID로 생성된 PDF를 조회하는 In Port입니다. */
public interface FindReportPdfUseCase {
	/**
	 * 저장된 리포트 PDF를 조회합니다.
	 *
	 * @param command 리포트 PDF 조회 명령
	 * @return 조회한 PDF 문서
	 */
	ReportPdfResult findReportPdf(FindReportPdfCommand command);
}
