package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.port.out.BrokerStockPort;
import kr.ai.tomas.trading.application.port.out.StockCachePort;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;
import kr.ai.tomas.trading.domain.type.StockWarningType;

@ExtendWith(MockitoExtension.class)
class FindStockServiceTest {
	@Mock
	private BrokerStockPort brokerPort;
	@Mock
	private StockCachePort cachePort;
	private FindStockService service;

	@BeforeEach
	void setUp() {
		service = new FindStockService(brokerPort, cachePort);
	}

	@Test
	void 종목_기본_정보는_캐시가_없으면_외부에서_조회해_저장한다() {
		final StockCommand.Stocks command = new StockCommand.Stocks(List.of(new Symbol("AAPL")));
		final StockResult.Stocks expected = stocks();
		when(cachePort.findStocks(command)).thenReturn(Optional.empty());
		when(brokerPort.findStocks(command)).thenReturn(expected);
		when(cachePort.saveStocks(command, expected)).thenReturn(expected);

		assertThat(service.findStocks(command)).isEqualTo(expected);
		verify(cachePort).saveStocks(command, expected);
	}

	@Test
	void 종목_기본_정보는_캐시가_있으면_외부를_조회하지_않는다() {
		final StockCommand.Stocks command = new StockCommand.Stocks(List.of(new Symbol("AAPL")));
		final StockResult.Stocks expected = stocks();
		when(cachePort.findStocks(command)).thenReturn(Optional.of(expected));

		assertThat(service.findStocks(command)).isEqualTo(expected);
		verifyNoInteractions(brokerPort);
	}

	@Test
	void 전체_종목은_캐시가_없으면_외부에서_조회해_저장한다() {
		final StockCommand.AllStocks command = new StockCommand.AllStocks(
			StockMarket.KOSPI, StockStatus.ACTIVE, null, null);
		final StockResult.AllStocks expected = new StockResult.AllStocks(
			List.of(new StockResult.ListedStock("005930", "삼성전자", SecurityType.STOCK, true, "KR7005930003")));
		when(cachePort.findAllStocks(command)).thenReturn(Optional.empty());
		when(brokerPort.findAllStocks(command)).thenReturn(expected);
		when(cachePort.saveAllStocks(command, expected)).thenReturn(expected);

		assertThat(service.findAllStocks(command)).isEqualTo(expected);
		verify(cachePort).saveAllStocks(command, expected);
	}

	@Test
	void 전체_종목은_캐시가_있으면_외부를_조회하지_않는다() {
		final StockCommand.AllStocks command = new StockCommand.AllStocks(
			StockMarket.KOSPI, StockStatus.ACTIVE, null, null);
		final StockResult.AllStocks expected = new StockResult.AllStocks(List.of());
		when(cachePort.findAllStocks(command)).thenReturn(Optional.of(expected));

		assertThat(service.findAllStocks(command)).isEqualTo(expected);
		verifyNoInteractions(brokerPort);
	}

	@Test
	void 투자_유의_종목은_캐시하지_않고_외부_포트에_위임한다() {
		final StockCommand.Warnings command = new StockCommand.Warnings(new Symbol("AAPL"));
		final StockResult.Warnings expected = new StockResult.Warnings(
			List.of(new StockResult.Warning(StockWarningType.INVESTMENT_WARNING, "KRX", LocalDate.EPOCH, null)));
		when(brokerPort.findWarnings(command)).thenReturn(expected);

		assertThat(service.findWarnings(command)).isEqualTo(expected);
		verifyNoInteractions(cachePort);
	}

	private StockResult.Stocks stocks() {
		return new StockResult.Stocks(List.of(new StockResult.StockInfo(
			"AAPL", "애플", "Apple Inc.", "US0378331005",
			StockMarket.NASDAQ, SecurityType.STOCK, true, StockStatus.ACTIVE, Currency.USD,
			LocalDate.EPOCH, null, BigDecimal.TEN, null, null)));
	}
}
