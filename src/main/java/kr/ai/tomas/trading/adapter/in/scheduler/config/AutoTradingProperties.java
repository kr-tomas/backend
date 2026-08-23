package kr.ai.tomas.trading.adapter.in.scheduler.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * trading.auto-trading 설정 영역에서 바인딩하는 자동매매 실행 설정입니다.
 *
 * @param accountId 자동매매를 수행할 계좌 식별자
 * @param buyRatio 매수 시 사용할 매수 가능 금액 비율
 * @param korea 한국장 자동매매 설정
 * @param unitedStates 미국장 자동매매 설정
 */
@ConfigurationProperties(prefix = "trading.auto-trading")
public record AutoTradingProperties(
	String accountId,
	BigDecimal buyRatio,
	MarketOption korea,
	MarketOption unitedStates
) {
	/**
	 * 시장별 자동매매 실행 설정입니다.
	 *
	 * @param enabled 해당 시장의 자동매매 실행 여부
	 * @param cron 실행 주기
	 * @param zone 실행 주기를 해석할 시간대
	 */
	public record MarketOption(
		boolean enabled,
		String cron,
		String zone
	) {
	}
}
