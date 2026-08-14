package kr.ai.tomas.account.domain.type;

/** 계좌의 보유 주식과 거래 내역에서 사용하는 거래소입니다. */
public enum Market {
	KOSPI(Country.KR),
	KOSDAQ(Country.KR),
	NYSE(Country.USA),
	NASDAQ(Country.USA),
	AMEX(Country.USA),
	KR_ETC(Country.KR),
	US_ETC(Country.USA);

	private final Country country;

	Market(final Country country) {
		this.country = country;
	}

	public Country country() {
		return country;
	}
}
