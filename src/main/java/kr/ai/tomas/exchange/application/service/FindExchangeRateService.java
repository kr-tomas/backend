package kr.ai.tomas.exchange.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.in.FindExchangeRateUseCase;
import kr.ai.tomas.exchange.application.port.out.ExchangeRateCachePort;
import kr.ai.tomas.exchange.application.port.out.ExchangeRatePort;
import kr.ai.tomas.exchange.domain.ExchangeRate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class FindExchangeRateService implements FindExchangeRateUseCase {
	private final ExchangeRatePort exchangeRatePort;
	private final ExchangeRateCachePort exchangeRateCachePort;

	@Override
	public ExchangeRate findExchangeRate(final FindExchangeRateCommand command) {
		log.info("Finding exchange rate. baseCurrency={}, quoteCurrency={}, amount={}",
			command.baseCurrency(), command.quoteCurrency(), command.amount());
		return exchangeRateCachePort.find(command).orElseGet(() -> {
			final ExchangeRate exchangeRate = exchangeRatePort.findExchangeRate(command);
			return exchangeRateCachePort.save(command, exchangeRate);
		});
	}
}
