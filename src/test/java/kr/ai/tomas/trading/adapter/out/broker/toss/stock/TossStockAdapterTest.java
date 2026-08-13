package kr.ai.tomas.trading.adapter.out.broker.toss.stock;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.StockMarket;

@ExtendWith(MockitoExtension.class)
class TossStockAdapterTest {
	private TossStockAdapter adapter;
	@Mock
	private TossStockClient client;
	@Mock
	private TossBrokerAuthTokenProvider tokenProvider;

	@BeforeEach
	void setUp() {
		adapter = new TossStockAdapter(client, tokenProvider);
		when(tokenProvider.provider()).thenReturn(new AuthTokenResult(
			Broker.TOSS, "token", "Bearer", LocalDateTime.now().plusHours(1)));
	}

	@Test
	void 모든_종목_정보_응답을_공통_결과로_변환한다() {
		final StockCommand.Stocks stocks = new StockCommand.Stocks(List.of(new Symbol("AAPL")));
		final StockCommand.AllStocks allStocks = new StockCommand.AllStocks(StockMarket.KOSPI, null, null, null);
		final StockCommand.Warnings warnings = new StockCommand.Warnings(new Symbol("AAPL"));
		final TossStocksResponse stocksResponse = mock(TossStocksResponse.class);
		final TossAllStocksResponse allStocksResponse = mock(TossAllStocksResponse.class);
		final TossStockWarningsResponse warningsResponse = mock(TossStockWarningsResponse.class);
		when(client.findStocks("token", stocks)).thenReturn(stocksResponse);
		when(client.findAllStocks("token", allStocks)).thenReturn(allStocksResponse);
		when(client.findWarnings("token", warnings)).thenReturn(warningsResponse);
		when(stocksResponse.toResult()).thenReturn(mock(StockResult.Stocks.class));
		when(allStocksResponse.toResult()).thenReturn(mock(StockResult.AllStocks.class));
		when(warningsResponse.toResult()).thenReturn(mock(StockResult.Warnings.class));

		assertThat(adapter.findStocks(stocks)).isSameAs(stocksResponse.toResult());
		assertThat(adapter.findAllStocks(allStocks)).isSameAs(allStocksResponse.toResult());
		assertThat(adapter.findWarnings(warnings)).isSameAs(warningsResponse.toResult());
	}
}
