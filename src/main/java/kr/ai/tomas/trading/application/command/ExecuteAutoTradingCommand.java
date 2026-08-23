package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.trading.domain.type.Market;

/**
 * 자동매매 실행 조건입니다.
 *
 * @param accountId 자동매매를 수행할 계좌 식별자
 * @param buyRatio 매수 시 사용할 매수 가능 금액 비율
 * @param market 자동매매 대상 국가 단위 시장
 */
public record ExecuteAutoTradingCommand(
	ObjectId accountId,
	BigDecimal buyRatio,
	Market market,
	LlmProvider provider
) {
}
