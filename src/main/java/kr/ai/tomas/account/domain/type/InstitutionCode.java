package kr.ai.tomas.account.domain.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InstitutionCode {
	KOREA_INVESTMENT_AND_SECURITIES("243", "한국투자증권"),
	KIWOOM("264", "KIWOOM"),
	TOSS_SECURITIES("271", "TOSS_SECURITIES"),
	;

	private final String bankCode;
	private final String name;
}
