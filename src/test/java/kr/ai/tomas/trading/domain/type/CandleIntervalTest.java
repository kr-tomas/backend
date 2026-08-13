package kr.ai.tomas.trading.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

class CandleIntervalTest {
	@ParameterizedTest
	@CsvSource({"1m,MINUTE", "1d,DAY"})
	void 지원하는_캔들_주기를_변환한다(final String code, final CandleInterval expected) {
		assertThat(CandleInterval.from(code)).isEqualTo(expected);
		assertThat(expected.code()).isEqualTo(code);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"", "5m", "1h"})
	void 지원하지_않는_캔들_주기를_거부한다(final String code) {
		assertThatThrownBy(() -> CandleInterval.from(code))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.UNSUPPORTED_CANDLE_INTERVAL.getCode());
	}
}
