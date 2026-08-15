package kr.ai.tomas.trading.adapter.out.broker.toss.exchangerate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.ExchangeRateResult;
import kr.ai.tomas.trading.domain.type.Broker;

/**
 * 토스증권 환율 조회 응답입니다.
 *
 * @param result 환율 조회 결과
 */
public record TossExchangeRateResponse(
	@JsonProperty("result")
	TossExchangeRate result
) {
	/**
	 * 토스증권 응답을 애플리케이션 환율 조회 결과로 변환합니다.
	 *
	 * @return 변환된 환율 조회 결과
	 */
	public ExchangeRateResult toResult() {
		return new ExchangeRateResult(
			Broker.TOSS,
			result.baseCurrency(),
			result.quoteCurrency(),
			result.rate(),
			result.midRate(),
			result.basisPoint(),
			result.rateChangeType(),
			result.validFrom(),
			result.validUntil()
		);
	}

	public record TossExchangeRate(
		Currency baseCurrency,
		Currency quoteCurrency,
		BigDecimal rate,
		BigDecimal midRate,
		BigDecimal basisPoint,
		String rateChangeType,
		OffsetDateTime validFrom,
		OffsetDateTime validUntil
	) {
	}
}
