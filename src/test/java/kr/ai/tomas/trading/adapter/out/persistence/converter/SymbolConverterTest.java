package kr.ai.tomas.trading.adapter.out.persistence.converter;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.Symbol;

class SymbolConverterTest {
	private final SymbolConverter converter = new SymbolConverter();

	@Test
	void 심볼을_문자열로_변환한다() {
		assertThat(converter.convertToDatabaseColumn(new Symbol("005930"))).isEqualTo("005930");
		assertThat(converter.convertToDatabaseColumn(null)).isNull();
	}

	@Test
	void 문자열을_심볼로_변환한다() {
		assertThat(converter.convertToEntityAttribute("aapl")).isEqualTo(new Symbol("AAPL"));
		assertThat(converter.convertToEntityAttribute(null)).isNull();
	}
}
