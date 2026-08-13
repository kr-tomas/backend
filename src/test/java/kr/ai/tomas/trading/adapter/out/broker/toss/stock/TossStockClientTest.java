package kr.ai.tomas.trading.adapter.out.broker.toss.stock;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;

@ExtendWith(MockitoExtension.class)
class TossStockClientTest {
	private static final String BASE_URL = "https://openapi.tossinvest.com";
	private TossStockClient client;
	@Mock
	private RestTemplate restTemplate;
	@Mock
	private TossBrokerProperties properties;
	@Spy
	private TossRequestFactory requestFactory = new TossRequestFactory();
	@Spy
	private TossApiExecutor apiExecutor = new TossApiExecutor(new TossErrorTranslator());

	@BeforeEach
	void setUp() {
		client = new TossStockClient(restTemplate, properties, requestFactory, apiExecutor);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
	}

	@Test
	void 종목_기본_정보를_심볼_목록으로_조회한다() {
		when(properties.getFindStocksPath()).thenReturn("/api/v1/stocks");
		final TossStocksResponse expected = mock(TossStocksResponse.class);
		stub("/api/v1/stocks?symbols=005930,AAPL", expected, TossStocksResponse.class);

		assertThat(client.findStocks("token", new StockCommand.Stocks(
			List.of(new Symbol("005930"), new Symbol("AAPL"))))).isSameAs(expected);
	}

	@Test
	void 전체_종목을_모든_필터와_함께_조회한다() {
		when(properties.getFindAllStocksPath()).thenReturn("/api/v1/stocks/all");
		final TossAllStocksResponse expected = mock(TossAllStocksResponse.class);
		stub("/api/v1/stocks/all?market=KOSPI&status=ACTIVE&securityType=STOCK&commonShare=true",
			expected, TossAllStocksResponse.class);

		assertThat(client.findAllStocks("token", new StockCommand.AllStocks(
			StockMarket.KOSPI, StockStatus.ACTIVE, SecurityType.STOCK, true))).isSameAs(expected);
	}

	@Test
	void 전체_종목을_마켓만으로_조회한다() {
		when(properties.getFindAllStocksPath()).thenReturn("/api/v1/stocks/all");
		final TossAllStocksResponse expected = mock(TossAllStocksResponse.class);
		stub("/api/v1/stocks/all?market=KOSPI", expected, TossAllStocksResponse.class);

		assertThat(client.findAllStocks("token", new StockCommand.AllStocks(
			StockMarket.KOSPI, null, null, null))).isSameAs(expected);
	}

	@Test
	void 투자_유의_종목을_심볼_경로로_조회한다() {
		when(properties.getFindStockWarningsPath()).thenReturn("/api/v1/stocks/{symbol}/warnings");
		final TossStockWarningsResponse expected = mock(TossStockWarningsResponse.class);
		stub("/api/v1/stocks/AAPL/warnings", expected, TossStockWarningsResponse.class);

		assertThat(client.findWarnings("token", new StockCommand.Warnings(new Symbol("AAPL")))).isSameAs(expected);
	}

	private <T> void stub(final String path, final T response, final Class<T> type) {
		when(restTemplate.exchange(
			eq(BASE_URL + path), eq(HttpMethod.GET), any(HttpEntity.class), eq(type)
		)).thenReturn(ResponseEntity.ok(response));
	}
}
