package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.type.Broker;

/**
 * 자동매매 실행 조건입니다.
 *
 * @param broker 자동매매를 수행할 증권사
 * @param accountSequence 자동매매를 수행할 계좌 일련번호
 * @param buyRatio 매수 시 사용할 매수 가능 금액 비율
 */
public record ExecuteAutoTradingCommand(
	Broker broker,
	int accountSequence,
	BigDecimal buyRatio
) {
}
