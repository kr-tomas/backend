package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.currency.Currency;

class TossMarketDataResponseTest {
	private static final OffsetDateTime AT = OffsetDateTime.parse("2026-03-25T09:30:00+09:00");

	@Test
	void 국내와_미국_현재가를_공통_결과로_변환한다() {
		final TossPricesResponse response = new TossPricesResponse(List.of(
			new TossPricesResponse.TossPrice("005930", AT, new BigDecimal("72000"), Currency.KRW),
			new TossPricesResponse.TossPrice("AAPL", null, new BigDecimal("185.70"), Currency.USD)
		));

		final var result = response.toResult();
		assertThat(result.items()).hasSize(2);
		assertThat(result.items().getFirst().timestamp()).isEqualTo(AT.toInstant());
		assertThat(result.items().getLast().timestamp()).isNull();
	}

	@Test
	void 캔들을_공통_결과로_변환한다() {
		final TossCandlesResponse response = new TossCandlesResponse(new TossCandlesResponse.TossCandlePage(
			List.of(new TossCandlesResponse.TossCandle(AT, bd("1"), bd("2"), bd("0.5"), bd("1.5"),
				bd("100"), Currency.USD)), AT));

		final var result = response.toResult();
		assertThat(result.items().getFirst().timestamp()).isEqualTo(AT.toInstant());
		assertThat(result.nextBefore()).isEqualTo(AT);
	}

	@Test
	void 체결_호가_가격제한을_공통_결과로_변환한다() {
		final var trades = new TossTradesResponse(List.of(
			new TossTradesResponse.TossTrade(bd("10"), bd("2"), AT, Currency.USD))).toResult();
		final var orderbook = new TossOrderbookResponse(new TossOrderbookResponse.TossOrderbook(
			null, Currency.USD, List.of(new TossOrderbookResponse.TossEntry(bd("11"), bd("1"))),
			List.of(new TossOrderbookResponse.TossEntry(bd("10"), bd("2"))))).toResult();
		final var limits = new TossPriceLimitsResponse(new TossPriceLimitsResponse.TossPriceLimits(
			AT, null, null, Currency.USD)).toResult();

		assertThat(trades.items().getFirst().timestamp()).isEqualTo(AT.toInstant());
		assertThat(orderbook.timestamp()).isNull();
		assertThat(orderbook.asks().getFirst().price()).isEqualByComparingTo("11");
		assertThat(limits.upperLimitPrice()).isNull();
	}

	private BigDecimal bd(final String value) {
		return new BigDecimal(value);
	}
}
