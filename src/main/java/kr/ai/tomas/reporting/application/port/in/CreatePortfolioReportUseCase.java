package kr.ai.tomas.reporting.application.port.in;

import kr.ai.tomas.reporting.application.result.PortfolioReportResult;

public interface CreatePortfolioReportUseCase {
	/** 요청한 증권사 계좌 상태를 조회하여 포트폴리오 리포트를 생성합니다. */
	PortfolioReportResult createPortfolioReport(String brokerCode, int accountSequence);
}
