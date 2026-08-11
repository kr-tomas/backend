package kr.ai.tomas.exchange.adapter.out.naver;

import static kr.ai.tomas.exchange.domain.exception.ExchangeErrorCode.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.out.ExchangeRatePort;
import kr.ai.tomas.exchange.domain.ExchangeRate;
import kr.ai.tomas.exchange.domain.exception.ExchangeException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class NaverExchangeRateAdapter implements ExchangeRatePort {
	private static final String PROVIDER = "NAVER";

	private final NaverExchangeRateClient client;
	private final Clock clock;

	@Override
	public ExchangeRate findExchangeRate(final FindExchangeRateCommand command) {
		final NaverExchangeRateResponse response = client.findExchangeRate(command);
		if (response.country() == null || response.country().size() < 2) {
			throw new ExchangeException(EXCHANGE_RATE_RESPONSE_INVALID);
		}
		try {
			final BigDecimal convertedAmount = number(response.country().get(1).value());
			final BigDecimal rate = convertedAmount.divide(command.amount(), 8, RoundingMode.HALF_UP);
			return ExchangeRate.builder()
				.baseCurrency(command.baseCurrency())
				.quoteCurrency(command.quoteCurrency())
				.baseAmount(command.amount())
				.convertedAmount(convertedAmount)
				.rate(rate)
				.quotedAt(Instant.now(clock))
				.provider(PROVIDER)
				.build();
		} catch (NumberFormatException | ArithmeticException exception) {
			throw new ExchangeException(EXCHANGE_RATE_RESPONSE_INVALID, exception);
		}
	}

	private BigDecimal number(final String value) {
		return new BigDecimal(value.replace(",", ""));
	}
}
