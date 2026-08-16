package kr.ai.tomas.trading.adapter.in.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult.BrokerAccount;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.DailyProfitLoss;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.Holding;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.HoldingCost;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.HoldingDailyProfitLoss;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.HoldingMarketValue;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.HoldingProfitLoss;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.MarketValue;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.MoneyByCurrency;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.ProfitLoss;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.event.BrokerSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;
import kr.ai.tomas.trading.event.PortfolioDataRequestedEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CollectPortfolioDataEventListenerTest {
	/** 토스증권 조회 결과를 리포트 이벤트 스냅샷으로 변환하는지 검증합니다. */
	@Test
	void 토스증권_계좌_잔액_보유종목을_수집한다() {
		/* given */
		final FindAccountsUseCase accountsUseCase = mock(FindAccountsUseCase.class);
		final FindBalanceUseCase balanceUseCase = mock(FindBalanceUseCase.class);
		final FindHoldingsUseCase holdingsUseCase = mock(FindHoldingsUseCase.class);
		when(accountsUseCase.findAccounts(any())).thenReturn(
			new BrokerAccountsResult(Broker.TOSS, List.of(
				new BrokerAccount("first-account", 1), new BrokerAccount("1234567890", 2))));
		when(balanceUseCase.findBalance(any())).thenAnswer(invocation -> {
			final Currency currency = invocation.<FindBalanceCommand>getArgument(0).currency();
			return currency == Currency.KRW
				? new BalanceResult(Broker.TOSS, Currency.KRW, bd("500000"))
				: new BalanceResult(Broker.TOSS, Currency.USD, bd("350.25"));
		});
		when(holdingsUseCase.findHoldings(any())).thenReturn(holdings());
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		final EventTrace trace = trace();
		final EventTraceContext traceContext = new EventTraceContext();
		traceContext.push(trace.next());
		final var listener = new CollectPortfolioDataEventListener(
			accountsUseCase, balanceUseCase, holdingsUseCase, traceContext, Clock.fixed(now, ZoneOffset.UTC));
		log.info("Testing Toss portfolio collection event.");

		/* when */
		final PortfolioDataCollectedEvent result = listener.collect(
			PortfolioDataRequestedEvent.builder()
				.trace(trace).requestId("portfolio-request").broker(new BrokerSnapshot("TOSS"))
				.accountSequence(2).requestedAt(now.minusSeconds(1)).build());
		traceContext.pop();

		/* then */
		assertThat(result.requestId()).isEqualTo("portfolio-request");
		assertThat(result.broker().code()).isEqualTo("TOSS");
		assertThat(result.account().accountSequence()).isEqualTo(2);
		assertThat(result.reportId()).isEqualTo("20260810-120000-TOSS-1234567890");
		assertThat(result.collectedAt()).isEqualTo(now);
		assertThat(result.buyingPower().krw()).isEqualByComparingTo("500000");
		assertThat(result.buyingPower().usd()).isEqualByComparingTo("350.25");
		assertThat(result.summary().marketValue().krw()).isEqualByComparingTo("1100000");
		assertThat(result.holdings()).singleElement().satisfies(holding -> {
			assertThat(holding.symbol()).isEqualTo("005930");
			assertThat(holding.profitRate()).isEqualByComparingTo("10");
		});
		verify(accountsUseCase).findAccounts(argThat(command -> command.broker() == Broker.TOSS));
		verify(balanceUseCase).findBalance(argThat(command -> command.accountSequence() == 2
			&& command.currency() == Currency.KRW));
		verify(balanceUseCase).findBalance(argThat(command -> command.accountSequence() == 2
			&& command.currency() == Currency.USD));
		verify(holdingsUseCase).findHoldings(argThat(command -> command.accountSequence() == 2
			&& command.symbol() == null));
	}

	/** 토스증권 계좌가 없으면 공통 Trading 오류를 반환하는지 검증합니다. */
	@Test
	void 토스증권_계좌가_없으면_TradingException이_발생한다() {
		/* given */
		final FindAccountsUseCase accountsUseCase = mock(FindAccountsUseCase.class);
		when(accountsUseCase.findAccounts(any())).thenReturn(new BrokerAccountsResult(Broker.TOSS, List.of()));
		final var listener = new CollectPortfolioDataEventListener(accountsUseCase, mock(FindBalanceUseCase.class),
			mock(FindHoldingsUseCase.class), new EventTraceContext(), Clock.systemUTC());

		/* when & then */
		assertThatThrownBy(() -> listener.collect(
			PortfolioDataRequestedEvent.builder()
				.trace(trace()).requestId("portfolio-request").broker(new BrokerSnapshot("TOSS"))
				.accountSequence(1).requestedAt(Instant.now()).build()))
			.isInstanceOf(TradingException.class)
			.hasFieldOrPropertyWithValue("code", "BROK00002");
	}

	/** 테스트용 보유 자산 결과를 생성합니다. */
	private static HoldingAssetsResult holdings() {
		final MoneyByCurrency purchase = new MoneyByCurrency(bd("1000000"), bd("0"));
		final MoneyByCurrency market = new MoneyByCurrency(bd("1100000"), bd("0"));
		final MoneyByCurrency profit = new MoneyByCurrency(bd("100000"), bd("0"));
		final MoneyByCurrency daily = new MoneyByCurrency(bd("10000"), bd("0"));
		final Holding holding = new Holding("005930", "삼성전자", "KR", Currency.KRW, bd("10"), bd("110000"),
			bd("100000"), new HoldingMarketValue(bd("1000000"), bd("1100000"), bd("1100000")),
			new HoldingProfitLoss(bd("100000"), bd("100000"), bd("10"), bd("10")),
			new HoldingDailyProfitLoss(bd("10000"), bd("1")), new HoldingCost(bd("0"), bd("0")));
		return new HoldingAssetsResult(Broker.TOSS, purchase, new MarketValue(market, market),
			new ProfitLoss(profit, profit, bd("10"), bd("10")), new DailyProfitLoss(daily, bd("1")), List.of(holding));
	}

	private static BigDecimal bd(final String value) {
		return new BigDecimal(value);
	}

	private static EventTrace trace() {
		return EventTrace.original(new EventId("2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
	}
}
