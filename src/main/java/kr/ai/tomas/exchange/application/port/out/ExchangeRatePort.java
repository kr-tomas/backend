package kr.ai.tomas.exchange.application.port.out;

import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.domain.ExchangeRate;

public interface ExchangeRatePort {
	ExchangeRate findExchangeRate(FindExchangeRateCommand command);
}
