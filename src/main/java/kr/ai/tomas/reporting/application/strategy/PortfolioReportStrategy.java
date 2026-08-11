package kr.ai.tomas.reporting.application.strategy;

import kr.ai.tomas.exchange.event.ExchangeRateCollectedEvent;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;

/** 증권사별 포트폴리오 리포트 렌더링 전략입니다. */
public interface PortfolioReportStrategy {
	/** 이 전략이 지원하는 증권사 코드입니다. */
	String brokerCode();

	/** 수집된 계좌 데이터를 Markdown으로 렌더링합니다. */
	String render(PortfolioDataCollectedEvent event, ExchangeRateCollectedEvent exchangeRate);
}
