package kr.ai.tomas.reporting.application.service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import kr.ai.tomas.reporting.application.result.PortfolioReportResult;

@Component
public class PortfolioReportCompletionRegistry {
	private final Map<String, PortfolioReportResult> completedReports = new ConcurrentHashMap<>();

	/** 완료된 포트폴리오 리포트 결과를 내부 요청 식별자로 보관합니다. */
	public void complete(final String requestId, final PortfolioReportResult result) {
		completedReports.put(requestId, result);
	}

	/** 내부 요청 식별자로 완료 결과를 조회합니다. */
	public Optional<PortfolioReportResult> find(final String requestId) {
		return Optional.ofNullable(completedReports.get(requestId));
	}
}
