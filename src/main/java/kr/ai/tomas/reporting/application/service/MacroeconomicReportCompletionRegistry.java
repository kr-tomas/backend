package kr.ai.tomas.reporting.application.service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import kr.ai.tomas.reporting.application.result.MacroeconomicReportResult;

@Component
public class MacroeconomicReportCompletionRegistry {
	private final Map<String, MacroeconomicReportResult> completedReports = new ConcurrentHashMap<>();

	/** 완료된 리포트 생성 결과를 이벤트 요청 식별자로 보관합니다. */
	public void complete(final MacroeconomicReportResult result) {
		completedReports.put(result.reportId(), result);
	}

	/** 리포트 식별자로 완료된 생성 결과를 조회합니다. */
	public Optional<MacroeconomicReportResult> find(final String reportId) {
		return Optional.ofNullable(completedReports.get(reportId));
	}
}
