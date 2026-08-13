package kr.ai.tomas.trading.application.command;

import static org.assertj.core.api.Assertions.*;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.CandleInterval;

class MarketDataCommandTest {
	@Test
	void 현재가_심볼은_최대_200개까지_허용한다() {
		assertThat(new MarketDataCommand.Prices(Collections.nCopies(200, new Symbol("AAPL"))).symbols()).hasSize(200);
		assertCode(() -> new MarketDataCommand.Prices(List.of()), TradingErrorCode.SYMBOL_COUNT_EXCEEDED);
		assertCode(() -> new MarketDataCommand.Prices(Collections.nCopies(201, new Symbol("AAPL"))),
			TradingErrorCode.SYMBOL_COUNT_EXCEEDED);
	}

	@Test
	void 캔들은_최대_200개까지_허용한다() {
		assertThat(new MarketDataCommand.Candles(new Symbol("AAPL"), CandleInterval.DAY, 200, null, true).count())
			.isEqualTo(200);
		assertCode(() -> new MarketDataCommand.Candles(new Symbol("AAPL"), CandleInterval.DAY, 0, null, true),
			TradingErrorCode.CANDLE_COUNT_EXCEEDED);
		assertCode(() -> new MarketDataCommand.Candles(new Symbol("AAPL"), CandleInterval.DAY, 201, null, true),
			TradingErrorCode.CANDLE_COUNT_EXCEEDED);
	}

	private void assertCode(
		final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable,
		final TradingErrorCode errorCode
	) {
		assertThatThrownBy(callable)
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(errorCode.getCode());
	}
}
