package kr.ai.tomas.exchange.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.common.format.Currency;

public record FindExchangeRateCommand(Currency baseCurrency, Currency quoteCurrency, BigDecimal amount) {
}
