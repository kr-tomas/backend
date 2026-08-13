package kr.ai.tomas.trading.adapter.out.broker.toss.stock;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;
import kr.ai.tomas.trading.domain.type.StockWarningType;

class TossStockResponseTest {
	@Test
	void 종목_기본_정보를_공통_결과로_변환한다() {
		final TossStocksResponse response = new TossStocksResponse(List.of(new TossStocksResponse.TossStock(
			"005930", "삼성전자", "Samsung Electronics", "KR7005930003",
			StockMarket.KOSPI, SecurityType.STOCK, true, StockStatus.ACTIVE, Currency.KRW,
			LocalDate.EPOCH, null, BigDecimal.TEN, null,
			new TossStocksResponse.TossKoreanMarketDetail(false, true, false, null))));

		final var result = response.toResult();
		assertThat(result.items()).hasSize(1);
		assertThat(result.items().getFirst().koreanMarketDetail().nxtSupported()).isTrue();
	}

	@Test
	void 종목_기본_정보가_없으면_종목_없음_예외를_던진다() {
		final TossStocksResponse response = new TossStocksResponse(List.of());

		assertThatThrownBy(response::toResult)
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.STOCK_NOT_FOUND.getCode());
	}

	@Test
	void 전체_종목을_공통_결과로_변환한다() {
		final TossAllStocksResponse response = new TossAllStocksResponse(List.of());

		assertThat(response.toResult().items()).isEmpty();
	}

	@Test
	void 투자_유의_종목을_공통_결과로_변환한다() {
		final TossStockWarningsResponse response = new TossStockWarningsResponse(List.of(
			new TossStockWarningsResponse.TossWarning(
				StockWarningType.INVESTMENT_WARNING, "KRX", LocalDate.EPOCH, null)));

		final var result = response.toResult();
		assertThat(result.items()).hasSize(1);
		assertThat(result.items().getFirst().warningType()).isEqualTo(StockWarningType.INVESTMENT_WARNING);
	}
}
