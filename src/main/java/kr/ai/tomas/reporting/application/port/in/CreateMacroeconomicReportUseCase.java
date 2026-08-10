package kr.ai.tomas.reporting.application.port.in;

import kr.ai.tomas.reporting.application.result.MacroeconomicReportResult;

public interface CreateMacroeconomicReportUseCase {
	/**
	 * Analysis 데이터를 조회하여 거시경제 Markdown 및 PDF 리포트를 생성합니다.
	 *
	 * @return 생성된 거시경제 리포트 정보
	 */
	MacroeconomicReportResult createMacroeconomicReport();
}
