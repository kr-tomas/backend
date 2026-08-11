package kr.ai.tomas.exchange.application.port.out;

import java.util.Optional;

import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.domain.ExchangeRate;

public interface ExchangeRateCachePort {
	Optional<ExchangeRate> find(FindExchangeRateCommand command);

	ExchangeRate save(FindExchangeRateCommand command, ExchangeRate exchangeRate);
}
