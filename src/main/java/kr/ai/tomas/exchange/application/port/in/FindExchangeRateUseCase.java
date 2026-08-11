package kr.ai.tomas.exchange.application.port.in;

import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.domain.ExchangeRate;

public interface FindExchangeRateUseCase {
	ExchangeRate findExchangeRate(FindExchangeRateCommand command);
}
