package kr.ai.tomas.trading.adapter.out.broker.toss.sellablequantity;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.SellableQuantityResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;

public record TossSellableQuantityResponse(
	@JsonProperty("result")
	TossSellableQuantity result
) {
	/**
	 * 토스증권 응답을 애플리케이션 매도 가능 수량 조회 결과로 변환합니다.
	 *
	 * @param symbol 조회한 종목 심볼
	 * @return 변환된 매도 가능 수량 조회 결과
	 */
	public SellableQuantityResult toResult(final Symbol symbol) {
		return new SellableQuantityResult(Broker.TOSS, symbol, result.sellableQuantity());
	}

	public record TossSellableQuantity(
		@JsonProperty("sellableQuantity")
		BigDecimal sellableQuantity
	) {
	}
}
