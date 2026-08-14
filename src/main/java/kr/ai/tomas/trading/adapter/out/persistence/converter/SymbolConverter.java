package kr.ai.tomas.trading.adapter.out.persistence.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kr.ai.tomas.trading.domain.Symbol;

/** 종목 심볼 값 객체와 데이터베이스 문자열을 변환합니다. */
@Converter
public class SymbolConverter implements AttributeConverter<Symbol, String> {
	@Override
	public String convertToDatabaseColumn(final Symbol attribute) {
		return attribute == null ? null : attribute.value();
	}

	@Override
	public Symbol convertToEntityAttribute(final String databaseValue) {
		return databaseValue == null ? null : new Symbol(databaseValue);
	}
}
