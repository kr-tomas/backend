package kr.ai.tomas.account.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MarketTest {
	@Test
	void 거래소별_국가정보를_반환한다() {
		/* given, when, then */
		assertThat(Market.KOSPI.country()).isEqualTo(Country.KR);
		assertThat(Market.KOSDAQ.country()).isEqualTo(Country.KR);
		assertThat(Market.KR_ETC.country()).isEqualTo(Country.KR);
		assertThat(Market.NYSE.country()).isEqualTo(Country.USA);
		assertThat(Market.NASDAQ.country()).isEqualTo(Country.USA);
		assertThat(Market.AMEX.country()).isEqualTo(Country.USA);
		assertThat(Market.US_ETC.country()).isEqualTo(Country.USA);
	}
}
