package kr.ai.tomas.trading.adapter.in.event;

import static kr.ai.tomas.trading.domain.exception.TradingErrorCode.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.context.event.EventListener;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.format.Currency;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult.BrokerAccount;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.Holding;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.MoneyByCurrency;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.AccountSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.HoldingSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.MoneySnapshot;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.PortfolioSummarySnapshot;
import kr.ai.tomas.trading.event.PortfolioDataRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class CollectPortfolioDataEventListener {
	private static final DateTimeFormatter REPORT_ID_FORMAT = DateTimeFormatter
		.ofPattern("yyyyMMdd-HHmmss")
		.withZone(ZoneId.of("Asia/Seoul"));

	private final FindAccountsUseCase findAccountsUseCase;
	private final FindBalanceUseCase findBalanceUseCase;
	private final FindHoldingsUseCase findHoldingsUseCase;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/** 토스증권 계좌, 원화·달러 매수 가능 금액과 보유 종목을 조회합니다. */
	@EventListener
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.NEXT)
	public PortfolioDataCollectedEvent collect(final PortfolioDataRequestedEvent event) {
		final Broker broker = Broker.from(event.broker().code());
		log.info("Collecting portfolio data. orgEventId={}, trzEventId={}, requestId={}, broker={}, accountSequence={}",
			event.trace().orgEventId(), event.trace().trzEventId(), event.requestId(), broker.code(),
			event.accountSequence());
		final BrokerAccount account = findAccountsUseCase.findAccounts(new FindAccountsCommand(broker))
			.account().stream()
			.filter(candidate -> candidate.accountSequence() == event.accountSequence())
			.findFirst()
			.orElseThrow(() -> new TradingException(ACCOUNT_NOT_FOUND));
		// TODO: Broker 이름을 넘겨주기
		final BalanceResult krwBalance = findBalanceUseCase.findBalance(
			new FindBalanceCommand(broker, account.accountSequence(), Currency.KRW));
		final BalanceResult usdBalance = findBalanceUseCase.findBalance(
			new FindBalanceCommand(broker, account.accountSequence(), Currency.USD));
		final HoldingAssetsResult holdings = findHoldingsUseCase.findHoldings(
			new FindHoldingAssetsCommand(broker, account.accountSequence(), null));
		final Instant collectedAt = Instant.now(clock);
		final String reportId = REPORT_ID_FORMAT.format(collectedAt) + '-' + broker.code() + '-'
			+ account.accountNumber();
		final PortfolioDataCollectedEvent result = PortfolioDataCollectedEvent.builder()
			.trace(eventTraceContext.current())
			.requestId(event.requestId())
			.reportId(reportId)
			.broker(event.broker())
			.collectedAt(collectedAt)
			.account(new AccountSnapshot(account.accountNumber(), account.accountSequence()))
			.buyingPower(new MoneySnapshot(krwBalance.cashBuyingPower(), usdBalance.cashBuyingPower()))
			.summary(toSummary(holdings))
			.holdings(holdings.items().stream().map(this::toSnapshot).toList())
			.build();
		log.info("Portfolio data collected. orgEventId={}, trzEventId={}, reportId={}, broker={}, holdingCount={}",
			result.trace().orgEventId(), result.trace().trzEventId(), result.reportId(), result.broker().code(),
			result.holdings().size());
		return result;
	}

	/** 계좌 합계 데이터를 이벤트 스냅샷으로 변환합니다. */
	private PortfolioSummarySnapshot toSummary(final HoldingAssetsResult result) {
		return PortfolioSummarySnapshot.builder()
			.totalPurchaseAmount(toSnapshot(result.totalPurchaseAmount()))
			.marketValue(toSnapshot(result.marketValue().amountAfterCost()))
			.profitLoss(toSnapshot(result.profitLoss().amountAfterCost()))
			.profitRate(result.profitLoss().rateAfterCost())
			.dailyProfitLoss(toSnapshot(result.dailyProfitLoss().amount()))
			.dailyProfitRate(result.dailyProfitLoss().rate())
			.build();
	}

	/** 통화별 금액을 이벤트 스냅샷으로 변환합니다. */
	private MoneySnapshot toSnapshot(final MoneyByCurrency money) {
		return new MoneySnapshot(money.krw(), money.usd());
	}

	/** 보유 종목을 이벤트 스냅샷으로 변환합니다. */
	private HoldingSnapshot toSnapshot(final Holding holding) {
		return HoldingSnapshot.builder()
			.symbol(holding.symbol())
			.name(holding.name())
			.marketCountry(holding.marketCountry())
			.currency(holding.currency())
			.quantity(holding.quantity())
			.lastPrice(holding.lastPrice())
			.averagePurchasePrice(holding.averagePurchasePrice())
			.marketValue(holding.marketValue().amountAfterCost())
			.profitLoss(holding.profitLoss().amountAfterCost())
			.profitRate(holding.profitLoss().rateAfterCost())
			.dailyProfitLoss(holding.dailyProfitLoss().amount())
			.dailyProfitRate(holding.dailyProfitLoss().rate())
			.build();
	}
}
