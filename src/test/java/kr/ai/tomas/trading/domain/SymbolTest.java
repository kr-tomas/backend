package kr.ai.tomas.trading.domain;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

class SymbolTest {
	@ParameterizedTest
	@ValueSource(strings = {"005930", " aapl ", "BRK.B", "BRK-B"})
	void 지원하는_심볼을_정규화한다(final String value) {
		assertThat(new Symbol(value).value()).isEqualTo(value.trim().toUpperCase());
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" ", "AAPL,MSFT", "AAPL/US", "삼성전자", "ABCDEFG"})
	void 지원하지_않는_심볼을_거부한다(final String value) {
		assertThatThrownBy(() -> new Symbol(value))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.UNSUPPORTED_SYMBOL.getCode());
	}
}
