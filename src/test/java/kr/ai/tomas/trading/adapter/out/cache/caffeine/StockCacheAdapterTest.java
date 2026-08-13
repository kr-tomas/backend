package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.infrastructure.cache.serializer.JacksonCacheSerializer;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.StockMarket;
import tools.jackson.databind.ObjectMapper;

class StockCacheAdapterTest {
	private final Cache<String, byte[]> stockInfo = Caffeine.newBuilder().build();
	private final Cache<String, byte[]> allStocks = Caffeine.newBuilder().build();
	private final StockCacheAdapter adapter = new StockCacheAdapter(
		new JacksonCacheSerializer(new ObjectMapper()), stockInfo, allStocks);

	@Test
	void 종목_기본_정보는_심볼_순서와_무관하게_캐시한다() {
		final StockCommand.Stocks command = new StockCommand.Stocks(
			List.of(new Symbol("AAPL"), new Symbol("005930")));
		final StockResult.Stocks result = new StockResult.Stocks(List.of());

		assertThat(adapter.findStocks(command)).isEmpty();
		assertThat(adapter.saveStocks(command, result)).isEqualTo(result);
		assertThat(adapter.findStocks(new StockCommand.Stocks(
			List.of(new Symbol("005930"), new Symbol("AAPL"))))).contains(result);
	}

	@Test
	void 전체_종목과_종목_기본_정보_캐시를_분리한다() {
		final StockCommand.AllStocks command = new StockCommand.AllStocks(StockMarket.KOSPI, null, null, null);
		final StockResult.AllStocks result = new StockResult.AllStocks(List.of());

		assertThat(adapter.findAllStocks(command)).isEmpty();
		assertThat(adapter.saveAllStocks(command, result)).isEqualTo(result);
		assertThat(adapter.findAllStocks(command)).contains(result);
		assertThat(stockInfo.estimatedSize()).isEqualTo(0);
		assertThat(allStocks.estimatedSize()).isEqualTo(1);
	}
}
