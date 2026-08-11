package kr.ai.tomas.reporting.application.strategy;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.trading.event.BrokerSnapshot;

/** 등록된 증권사별 포트폴리오 전략을 조회합니다. */
@Component
public class PortfolioReportStrategyRegistry {
	private final Map<String, PortfolioReportStrategy> strategies;

	/** Spring에 등록된 전략을 증권사 코드 기준의 불변 Map으로 구성합니다. */
	public PortfolioReportStrategyRegistry(final Map<String, PortfolioReportStrategy> registeredStrategies) {
		this.strategies = registeredStrategies.values().stream()
			.collect(Collectors.toUnmodifiableMap(
				strategy -> normalize(strategy.brokerCode()), Function.identity()));
	}

	/** 증권사 코드와 일치하는 리포트 전략을 반환합니다. */
	public PortfolioReportStrategy resolve(final BrokerSnapshot broker) {
		final PortfolioReportStrategy strategy = strategies.get(normalize(broker.code()));
		if (strategy == null) {
			throw new ReportingException(UNSUPPORTED_PORTFOLIO_REPORT_BROKER);
		}
		return strategy;
	}

	private String normalize(final String brokerCode) {
		return brokerCode.trim().toUpperCase(Locale.ROOT);
	}
}
