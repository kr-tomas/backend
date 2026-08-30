package kr.ai.tomas.account.domain.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InstitutionCode {
	KOREA_INVESTMENT_AND_SECURITIES("243", "한국투자증권", "KOREA_INVESTMENT"),
	KIWOOM("264", "키움증권", "KIWOOM"),
	TOSS_SECURITIES("271", "토스증권", "TOSS"),
	;

	private final String bankCode;
	private final String name;
	private final String broker;

	public static InstitutionCode fromBroker(final String broker) {
		for (final InstitutionCode institutionCode : values()) {
			if (institutionCode.broker.equals(broker)) {
				return institutionCode;
			}
		}
		throw new IllegalArgumentException("지원하지 않는 증권사입니다: " + broker);
	}
}
