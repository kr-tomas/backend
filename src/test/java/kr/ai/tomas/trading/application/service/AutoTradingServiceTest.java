package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.trading.application.command.ExecuteAutoTradingCommand;
import kr.ai.tomas.trading.application.command.PlaceStockOrderCommand;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketDataUseCase;
import kr.ai.tomas.trading.application.port.in.FindStockUseCase;
import kr.ai.tomas.trading.application.port.in.PlaceStockOrderUseCase;
import kr.ai.tomas.trading.application.port.out.MacroeconomicSummaryPort;
import kr.ai.tomas.trading.application.port.out.TradingAdvisorPort;
import kr.ai.tomas.trading.application.result.AutoTradingResult;
import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.application.result.MarketDataResult;
import kr.ai.tomas.trading.application.result.StockOrderResult;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.TradingAction;

class AutoTradingServiceTest {
	private static final String SYMBOL = "005930";
	private static final String ACCOUNT_NUMBER = "12345678901";
	private static final ObjectId ACCOUNT_ID = ObjectId.of("ACCT-BROK-20260821000000-aaaaaaaaaaa");

	private final FindAccountUseCase findAccountUseCase = mock(FindAccountUseCase.class);
	private final FindHoldingsUseCase findHoldingsUseCase = mock(FindHoldingsUseCase.class);
	private final FindStockUseCase findStockUseCase = mock(FindStockUseCase.class);
	private final FindMarketDataUseCase findMarketDataUseCase = mock(FindMarketDataUseCase.class);
	private final FindBalanceUseCase findBalanceUseCase = mock(FindBalanceUseCase.class);
	private final PlaceStockOrderUseCase placeStockOrderUseCase = mock(PlaceStockOrderUseCase.class);
	private final TradingAdvisorPort tradingAdvisorPort = mock(TradingAdvisorPort.class);
	private final MacroeconomicSummaryPort macroeconomicSummaryPort = mock(MacroeconomicSummaryPort.class);
	private final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase =
		mock(FindCustomerConfigurationUseCase.class);

	private final AutoTradingService autoTradingService = new AutoTradingService(
		findAccountUseCase, findHoldingsUseCase, findStockUseCase, findMarketDataUseCase,
		findBalanceUseCase, placeStockOrderUseCase, tradingAdvisorPort, macroeconomicSummaryPort,
		findCustomerConfigurationUseCase);

	AutoTradingServiceTest() {
		when(findCustomerConfigurationUseCase.findLatestBrokerCredential("TOSS"))
			.thenReturn(new BrokerCredentialResult(ACCOUNT_ID, "TOSS", "client-id", "client-secret"));
	}

	@Test
	void 보유_종목이_없으면_아무것도_주문하지_않는다() {
		/* given */
		when(findAccountUseCase.findAccount(ACCOUNT_ID)).thenReturn(account(1));
		when(findHoldingsUseCase.findHoldings(any())).thenReturn(holdings());

		/* when */
		final List<AutoTradingResult> results = autoTradingService.executeAutoTrading(command());

		/* then */
		assertThat(results).isEmpty();
		verifyNoInteractions(findStockUseCase, findMarketDataUseCase,
			macroeconomicSummaryPort, tradingAdvisorPort, placeStockOrderUseCase);
	}

	@Test
	void 매수_판단이면_매수_가능_금액_비율만큼_시장가로_매수한다() {
		/* given */
		givenContext(new BigDecimal("70000"));
		when(tradingAdvisorPort.advise(any())).thenReturn(TradingAction.BUY);
		when(findBalanceUseCase.findBalance(any()))
			.thenReturn(new BalanceResult(Broker.TOSS, Currency.KRW, new BigDecimal("1000000")));
		when(placeStockOrderUseCase.placeOrder(any())).thenReturn(orderResult());

		/* when */
		final List<AutoTradingResult> results = autoTradingService.executeAutoTrading(command());

		/* then */
		final ArgumentCaptor<PlaceStockOrderCommand> captor = ArgumentCaptor.forClass(PlaceStockOrderCommand.class);
		verify(placeStockOrderUseCase).placeOrder(captor.capture());
		assertThat(captor.getValue()).satisfies(order -> {
			assertThat(order.side()).isEqualTo(OrderSide.BUY);
			assertThat(order.orderType()).isEqualTo(OrderType.MARKET);
			assertThat(order.price()).isNull();
			assertThat(order.accountNumber()).isEqualTo(ACCOUNT_NUMBER);
			assertThat(order.quantity()).isEqualByComparingTo("1");
		});
		assertThat(results).singleElement().satisfies(result -> {
			assertThat(result.action()).isEqualTo(TradingAction.BUY);
			assertThat(result.requestId()).isEqualTo("REQUEST-ID");
			assertThat(result.failureCode()).isNull();
		});
	}

	@Test
	void 매도_판단이면_보유_수량_전량을_시장가로_매도한다() {
		/* given */
		givenContext(new BigDecimal("70000"));
		when(tradingAdvisorPort.advise(any())).thenReturn(TradingAction.SELL);
		when(placeStockOrderUseCase.placeOrder(any())).thenReturn(orderResult());

		/* when */
		final List<AutoTradingResult> results = autoTradingService.executeAutoTrading(command());

		/* then */
		final ArgumentCaptor<PlaceStockOrderCommand> captor = ArgumentCaptor.forClass(PlaceStockOrderCommand.class);
		verify(placeStockOrderUseCase).placeOrder(captor.capture());
		assertThat(captor.getValue().side()).isEqualTo(OrderSide.SELL);
		assertThat(captor.getValue().quantity()).isEqualByComparingTo("3");
		assertThat(results).singleElement()
			.extracting(AutoTradingResult::action)
			.isEqualTo(TradingAction.SELL);
		verifyNoInteractions(findBalanceUseCase);
	}

	@Test
	void 보유_판단이면_주문하지_않는다() {
		/* given */
		givenContext(new BigDecimal("70000"));
		when(tradingAdvisorPort.advise(any())).thenReturn(TradingAction.HOLD);

		/* when */
		final List<AutoTradingResult> results = autoTradingService.executeAutoTrading(command());

		/* then */
		assertThat(results).singleElement().satisfies(result -> {
			assertThat(result.action()).isEqualTo(TradingAction.HOLD);
			assertThat(result.quantity()).isEqualByComparingTo(BigDecimal.ZERO);
			assertThat(result.requestId()).isNull();
		});
		verifyNoInteractions(placeStockOrderUseCase);
	}

	@Test
	void 실시간_시세를_조회하지_못하면_주문하지_않는다() {
		/* given */
		givenContext(null);

		/* when */
		final List<AutoTradingResult> results = autoTradingService.executeAutoTrading(command());

		/* then */
		assertThat(results).singleElement()
			.extracting(AutoTradingResult::action)
			.isEqualTo(TradingAction.HOLD);
		verifyNoInteractions(tradingAdvisorPort, placeStockOrderUseCase);
	}

	@Test
	void 매수_수량이_한_주에_못_미치면_주문하지_않는다() {
		/* given */
		givenContext(new BigDecimal("70000"));
		when(tradingAdvisorPort.advise(any())).thenReturn(TradingAction.BUY);
		when(findBalanceUseCase.findBalance(any()))
			.thenReturn(new BalanceResult(Broker.TOSS, Currency.KRW, new BigDecimal("10000")));

		/* when */
		final List<AutoTradingResult> results = autoTradingService.executeAutoTrading(command());

		/* then */
		assertThat(results).singleElement()
			.extracting(AutoTradingResult::quantity)
			.isEqualTo(BigDecimal.ZERO);
		verifyNoInteractions(placeStockOrderUseCase);
	}

	@Test
	void 주문이_실패하면_실패_코드를_결과에_담는다() {
		/* given */
		givenContext(new BigDecimal("70000"));
		when(tradingAdvisorPort.advise(any())).thenReturn(TradingAction.SELL);
		when(placeStockOrderUseCase.placeOrder(any()))
			.thenThrow(new TradingException(TradingErrorCode.ORDER_MAX_AMOUNT_EXCEEDED));

		/* when */
		final List<AutoTradingResult> results = autoTradingService.executeAutoTrading(command());

		/* then */
		assertThat(results).singleElement().satisfies(result -> {
			assertThat(result.failureCode()).isEqualTo(TradingErrorCode.ORDER_MAX_AMOUNT_EXCEEDED.getCode());
			assertThat(result.quantity()).isEqualByComparingTo(BigDecimal.ZERO);
		});
	}

	@Test
	void 자동매매_대상_시장이_아닌_보유_종목은_주문하지_않는다() {
		/* given */
		givenContext(new BigDecimal("70000"));

		/* when */
		final List<AutoTradingResult> results = autoTradingService.executeAutoTrading(
			new ExecuteAutoTradingCommand(
				ACCOUNT_ID, new BigDecimal("0.1"), Market.US, LlmProvider.CHATGPT));

		/* then */
		assertThat(results).isEmpty();
		verifyNoInteractions(tradingAdvisorPort, placeStockOrderUseCase);
	}

	@Test
	void 계좌_일련번호가_없는_계좌면_예외가_발생한다() {
		/* given */
		when(findAccountUseCase.findAccount(ACCOUNT_ID)).thenReturn(account(null));

		/* when & then */
		assertThatThrownBy(() -> autoTradingService.executeAutoTrading(command()))
			.isInstanceOf(TradingException.class)
			.hasMessage(TradingErrorCode.ACCOUNT_NOT_FOUND.getMessage());
	}

	@Test
	void 증권사_인증정보가_없으면_자동매매를_실행하지_않는다() {
		/* given */
		when(findAccountUseCase.findAccount(ACCOUNT_ID)).thenReturn(account(1));
		when(findCustomerConfigurationUseCase.findLatestBrokerCredential("TOSS"))
			.thenThrow(new kr.ai.tomas.customer.domain.exception.CustomerException(
				kr.ai.tomas.customer.domain.exception.CustomerErrorCode.BROKER_CREDENTIAL_NOT_FOUND));

		/* when & then */
		assertThatThrownBy(() -> autoTradingService.executeAutoTrading(command()))
			.isInstanceOf(kr.ai.tomas.customer.domain.exception.CustomerException.class);
		verifyNoInteractions(findHoldingsUseCase, findStockUseCase, findMarketDataUseCase,
			macroeconomicSummaryPort, tradingAdvisorPort, placeStockOrderUseCase);
	}

	private void givenContext(final BigDecimal lastPrice) {
		when(findAccountUseCase.findAccount(ACCOUNT_ID)).thenReturn(account(1));
		when(findHoldingsUseCase.findHoldings(any())).thenReturn(holdings(holding()));
		when(findStockUseCase.findStocks(any())).thenReturn(new StockResult.Stocks(List.of(stock())));
		when(findMarketDataUseCase.findPrices(any())).thenReturn(new MarketDataResult.Prices(prices(lastPrice)));
		when(macroeconomicSummaryPort.summarize()).thenReturn("공포탐욕지수 50(NEUTRAL)");
	}

	private List<MarketDataResult.Price> prices(final BigDecimal lastPrice) {
		if (lastPrice == null) {
			return List.of();
		}
		return List.of(new MarketDataResult.Price(SYMBOL, Instant.EPOCH, lastPrice, Currency.KRW));
	}

	private ExecuteAutoTradingCommand command() {
		return new ExecuteAutoTradingCommand(
			ACCOUNT_ID, new BigDecimal("0.1"), Market.KR, LlmProvider.CHATGPT);
	}

	private AccountResult account(final Integer accountSequence) {
		return AccountResult.builder()
			.accountId(ACCOUNT_ID)
			.broker(Broker.TOSS.code())
			.accountNumber(ACCOUNT_NUMBER)
			.accountSequence(accountSequence)
			.build();
	}

	private HoldingAssetsResult holdings(final HoldingAssetsResult.Holding... items) {
		return new HoldingAssetsResult(Broker.TOSS, null, null, null, null, List.of(items));
	}

	private HoldingAssetsResult.Holding holding() {
		return new HoldingAssetsResult.Holding(SYMBOL, "삼성전자", "KR", Currency.KRW,
			new BigDecimal("3"), new BigDecimal("70000"), new BigDecimal("65000"), null,
			new HoldingAssetsResult.HoldingProfitLoss(new BigDecimal("15000"), null, new BigDecimal("7.69"), null),
			null, null);
	}

	private StockResult.StockInfo stock() {
		return new StockResult.StockInfo(SYMBOL, "삼성전자", "Samsung Electronics", "KR7005930003",
			StockMarket.KOSPI, null, true, null, Currency.KRW, null, null, null, null, null);
	}

	private StockOrderResult orderResult() {
		return new StockOrderResult("ORG-EVENT-ID", "REQUEST-ID", "BROKER-ORDER-ID",
			OrderRequestStatus.SUCCESS, Instant.EPOCH);
	}
}
