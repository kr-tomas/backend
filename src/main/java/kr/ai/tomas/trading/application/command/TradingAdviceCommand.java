package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import lombok.Builder;

/**
 * AI 에이전트에게 전달할 종목별 매매 판단 근거입니다.
 *
 * @param symbol 종목 심볼
 * @param name 종목명
 * @param currency 종목 거래 통화
 * @param lastPrice 실시간 현재가
 * @param quantity 보유 수량
 * @param averagePurchasePrice 평균 매입 단가
 * @param profitLossRate 평가 손익률
 * @param macroeconomicSummary 거시경제 지표 요약
 */
@Builder
public record TradingAdviceCommand(
	String symbol,
	LlmProvider provider,
	String name,
	Currency currency,
	BigDecimal lastPrice,
	BigDecimal quantity,
	BigDecimal averagePurchasePrice,
	BigDecimal profitLossRate,
	String macroeconomicSummary
) {
}
