package kr.ai.tomas.trading.adapter.in.scheduler;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * trading.auto-trading 설정 영역에서 바인딩하는 자동매매 실행 설정입니다.
 *
 * @param enabled 자동매매 실행 여부
 * @param broker 자동매매를 수행할 증권사 코드
 * @param accountSequence 자동매매를 수행할 계좌 일련번호
 * @param buyRatio 매수 시 사용할 매수 가능 금액 비율
 */
@ConfigurationProperties(prefix = "trading.auto-trading")
public record AutoTradingProperties(
	boolean enabled,
	String broker,
	int accountSequence,
	BigDecimal buyRatio
) {
}
