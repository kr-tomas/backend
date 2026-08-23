package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.type.TradingAction;
import lombok.Builder;

/**
 * 자동매매 회차에서 종목 한 건을 처리한 결과입니다.
 *
 * @param symbol 종목 심볼
 * @param action AI 에이전트가 내린 매매 판단
 * @param quantity 실제 주문한 수량, 주문하지 않았으면 {@code 0}
 * @param requestId 주문 요청 식별자, 주문하지 않았으면 {@code null}
 * @param failureCode 주문이 실패한 경우의 오류 코드, 실패하지 않았으면 {@code null}
 */
@Builder
public record AutoTradingResult(
	String symbol,
	TradingAction action,
	BigDecimal quantity,
	String requestId,
	String failureCode
) {
	/**
	 * 주문 없이 판단만 기록한 결과를 생성합니다.
	 *
	 * @param symbol 종목 심볼
	 * @param action AI 에이전트가 내린 매매 판단
	 * @return 주문하지 않은 자동매매 결과
	 */
	public static AutoTradingResult notOrdered(final String symbol, final TradingAction action) {
		return AutoTradingResult.builder()
			.symbol(symbol)
			.action(action)
			.quantity(BigDecimal.ZERO)
			.build();
	}
}
