package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;

public record BalanceResult(
	Broker broker,
	Currency currency,
	BigDecimal cashBuyingPower
) {
}
