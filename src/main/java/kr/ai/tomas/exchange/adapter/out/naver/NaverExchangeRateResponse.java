package kr.ai.tomas.exchange.adapter.out.naver;

import java.util.List;

public record NaverExchangeRateResponse(int pkid, int count, List<Country> country, String calculatorMessage) {
	public record Country(String value, String subValue, String currencyUnit) {
	}
}
