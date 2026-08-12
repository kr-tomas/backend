package kr.ai.tomas.reporting.application.strategy;

import static org.assertj.core.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.trading.event.BrokerSnapshot;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class PortfolioReportStrategyRegistryTest {
	/** 증권사 코드에 맞는 리포트 전략을 대소문자 구분 없이 반환합니다. */
	@Test
	void 증권사에_맞는_리포트_전략을_반환한다() {
		/* given */
		final TossPortfolioReportStrategy strategy = new TossPortfolioReportStrategy();
		final PortfolioReportStrategyRegistry registry = new PortfolioReportStrategyRegistry(Map.of("tossStrategy", strategy));
		log.info("Testing portfolio report strategy resolution. broker={}", "toss");

		/* when & then */
		assertThat(registry.resolve(new BrokerSnapshot(" toss "))).isSameAs(strategy);
		assertThat(strategy.brokerLogo().toMarkdown())
			.contains("logo-kr-toss-securities.png", "height=40px", "margin=8px 0", "align=left");
	}

	/** 등록되지 않은 증권사의 리포트 생성을 거부합니다. */
	@Test
	void 지원하지_않는_증권사는_ReportingException이_발생한다() {
		/* given */
		final PortfolioReportStrategyRegistry registry = new PortfolioReportStrategyRegistry(
			Map.of("tossStrategy", new TossPortfolioReportStrategy()));

		/* when & then */
		assertThatThrownBy(() -> registry.resolve(new BrokerSnapshot("KIWOOM")))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00021");
	}
}
