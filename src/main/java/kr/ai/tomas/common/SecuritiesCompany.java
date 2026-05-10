package kr.ai.tomas.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum SecuritiesCompany {
	KIWOOM("Kiwoom", "키움증권"),
	KOREAINVESTMENT("Koreainvestment", "한국투자증권");

	private final String enName;
	private final String krName;
}