package kr.ai.tomas.trading.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class StockMarketTest {
	@Test
	void 거래소를_조회하면_속한_국가_단위_시장을_반환한다() {
		/* given */
		/* when & then */
		assertThat(StockMarket.KOSPI.market()).isEqualTo(Market.KR);
		assertThat(StockMarket.KOSDAQ.market()).isEqualTo(Market.KR);
		assertThat(StockMarket.KR_ETC.market()).isEqualTo(Market.KR);
		assertThat(StockMarket.NYSE.market()).isEqualTo(Market.US);
		assertThat(StockMarket.NASDAQ.market()).isEqualTo(Market.US);
		assertThat(StockMarket.AMEX.market()).isEqualTo(Market.US);
		assertThat(StockMarket.US_ETC.market()).isEqualTo(Market.US);
	}
}
