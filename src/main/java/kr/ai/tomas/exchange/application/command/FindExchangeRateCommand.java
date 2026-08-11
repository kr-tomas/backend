package kr.ai.tomas.exchange.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.common.currency.Currency;

public record FindExchangeRateCommand(Currency baseCurrency, Currency quoteCurrency, BigDecimal amount) {
}
