package kr.ai.tomas.reporting.application.command;

import kr.ai.tomas.reporting.domain.ReportId;

/**
 * 리포트 PDF 조회 명령입니다.
 *
 * @param reportId 조회할 리포트 식별자
 */
public record FindReportPdfCommand(String reportId) {
	/** 검증된 리포트 식별자로 변환합니다. */
	public ReportId toReportId() {
		return new ReportId(reportId);
	}
}
