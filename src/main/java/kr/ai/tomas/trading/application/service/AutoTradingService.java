package kr.ai.tomas.trading.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.trading.application.command.ExecuteAutoTradingCommand;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.command.PlaceStockOrderCommand;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.command.TradingAdviceCommand;
import kr.ai.tomas.trading.application.port.in.ExecuteAutoTradingUseCase;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketDataUseCase;
import kr.ai.tomas.trading.application.port.in.FindStockUseCase;
import kr.ai.tomas.trading.application.port.in.PlaceStockOrderUseCase;
import kr.ai.tomas.trading.application.port.out.MacroeconomicSummaryPort;
import kr.ai.tomas.trading.application.port.out.TradingAdvisorPort;
import kr.ai.tomas.trading.application.result.AutoTradingResult;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult.Holding;
import kr.ai.tomas.trading.application.result.MarketDataResult.Price;
import kr.ai.tomas.trading.application.result.StockOrderResult;
import kr.ai.tomas.trading.application.result.StockResult.StockInfo;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.TradingAction;
import lombok.Builder;
import lombok.RequiredArgsConstructor;

/**
 * 보유 종목을 AI 에이전트 판단에 따라 자동으로 매매합니다.
 *
 * <p>자동매매 대상 시장에 속한 보유 종목마다 실시간 시세와 거시경제 지표를 근거로 매매 판단을 받고,
 * 매수는 매수 가능 금액의 지정 비율, 매도는 보유 수량 전량을 시장가로 주문합니다.
 */
@UseCase
@RequiredArgsConstructor
public class AutoTradingService implements ExecuteAutoTradingUseCase {
	private final FindAccountUseCase findAccountUseCase;
	private final FindHoldingsUseCase findHoldingsUseCase;
	private final FindStockUseCase findStockUseCase;
	private final FindMarketDataUseCase findMarketDataUseCase;
	private final FindBalanceUseCase findBalanceUseCase;
	private final PlaceStockOrderUseCase placeStockOrderUseCase;
	private final TradingAdvisorPort tradingAdvisorPort;
	private final MacroeconomicSummaryPort macroeconomicSummaryPort;
	private final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;

	@Override
	public List<AutoTradingResult> executeAutoTrading(final ExecuteAutoTradingCommand command) {
		final TradingAccount account = findAccount(command.accountId());
		findCustomerConfigurationUseCase.findLatestBrokerCredential(account.broker().code());
		final List<Holding> holdings = findHoldingsUseCase
			.findHoldings(new FindHoldingAssetsCommand(account.broker(), account.accountSequence(), null))
			.items();
		if (holdings.isEmpty()) {
			return List.of();
		}

		final AutoTradingContext context = createContext(new AutoTradingCondition(command, account), holdings);
		return holdings.stream()
			.filter(holding -> isTargetMarket(context, holding))
			.map(holding -> trade(context, holding))
			.toList();
	}

	/** 자동매매 대상 시장에 속한 보유 종목인지 확인합니다. */
	private boolean isTargetMarket(final AutoTradingContext context, final Holding holding) {
		final StockInfo stock = context.stocks().get(holding.symbol());
		return stock != null && stock.market().market() == context.command().market();
	}

	/** 등록된 계좌 식별자로 자동매매에 사용할 증권사, 계좌번호, 계좌 일련번호를 조회합니다. */
	private TradingAccount findAccount(final ObjectId accountId) {
		final AccountResult account = findAccountUseCase.findAccount(accountId);
		if (account.accountSequence() == null) {
			throw new TradingException(TradingErrorCode.ACCOUNT_NOT_FOUND);
		}
		return new TradingAccount(
			Broker.from(account.broker()), account.accountNumber(), account.accountSequence());
	}

	/** 회차 전체에서 재사용할 종목 정보, 실시간 시세, 거시경제 요약을 준비합니다. */
	private AutoTradingContext createContext(final AutoTradingCondition condition, final List<Holding> holdings) {
		final List<Symbol> symbols = holdings.stream()
			.map(holding -> new Symbol(holding.symbol()))
			.toList();
		return AutoTradingContext.builder()
			.command(condition.command())
			.account(condition.account())
			.stocks(findStocks(symbols))
			.prices(findPrices(symbols))
			.macroeconomicSummary(macroeconomicSummaryPort.summarize())
			.build();
	}

	/** 주문에 필요한 시장과 통화를 확인하기 위해 종목 기본 정보를 조회합니다. */
	private Map<String, StockInfo> findStocks(final List<Symbol> symbols) {
		return findStockUseCase.findStocks(new StockCommand.Stocks(symbols)).items().stream()
			.collect(Collectors.toMap(StockInfo::symbol, Function.identity()));
	}

	/** 매매 판단과 주문 수량 산정에 사용할 실시간 현재가를 조회합니다. */
	private Map<String, BigDecimal> findPrices(final List<Symbol> symbols) {
		return findMarketDataUseCase.findPrices(new MarketDataCommand.Prices(symbols)).items().stream()
			.collect(Collectors.toMap(Price::symbol, Price::lastPrice));
	}

	/** 종목 한 건의 매매 판단을 받아 주문까지 처리합니다. */
	private AutoTradingResult trade(final AutoTradingContext context, final Holding holding) {
		final StockInfo stock = context.stocks().get(holding.symbol());
		final BigDecimal lastPrice = context.prices().get(holding.symbol());
		if (lastPrice == null || lastPrice.signum() <= 0) {
			return AutoTradingResult.notOrdered(holding.symbol(), TradingAction.HOLD);
		}

		final TradingTarget target = new TradingTarget(holding, stock, lastPrice);
		final TradingAction action = tradingAdvisorPort.advise(toAdviceCommand(context, target));
		final BigDecimal quantity = switch (action) {
			case BUY -> buyQuantity(context, target);
			case SELL -> sellQuantity(target);
			case HOLD -> BigDecimal.ZERO;
		};
		if (quantity.signum() <= 0) {
			return AutoTradingResult.notOrdered(holding.symbol(), action);
		}
		return placeOrder(context, new OrderPlan(target, action, quantity));
	}

	/** 매매 판단 근거를 AI 에이전트 요청 형식으로 변환합니다. */
	private TradingAdviceCommand toAdviceCommand(final AutoTradingContext context, final TradingTarget target) {
		final Holding holding = target.holding();
		return TradingAdviceCommand.builder()
			.symbol(holding.symbol())
			.provider(context.command().provider())
			.name(holding.name())
			.currency(target.stock().currency())
			.lastPrice(target.lastPrice())
			.quantity(holding.quantity())
			.averagePurchasePrice(holding.averagePurchasePrice())
			.profitLossRate(holding.profitLoss().rate())
			.macroeconomicSummary(context.macroeconomicSummary())
			.build();
	}

	/** 매수 가능 금액의 지정 비율을 현재가로 나눠 매수 수량을 산정합니다. */
	private BigDecimal buyQuantity(final AutoTradingContext context, final TradingTarget target) {
		final TradingAccount account = context.account();
		final BigDecimal buyingPower = findBalanceUseCase.findBalance(new FindBalanceCommand(
			account.broker(), account.accountSequence(), target.stock().currency())).cashBuyingPower();
		return buyingPower.multiply(context.command().buyRatio())
			.divide(target.lastPrice(), 0, RoundingMode.DOWN);
	}

	/** 보유 수량 전량을 매도 수량으로 산정합니다. */
	private BigDecimal sellQuantity(final TradingTarget target) {
		return target.holding().quantity().setScale(0, RoundingMode.DOWN);
	}

	/** 산정된 수량으로 시장가 주문을 실행하고 처리 결과를 반환합니다. */
	private AutoTradingResult placeOrder(final AutoTradingContext context, final OrderPlan plan) {
		final String symbol = plan.target().holding().symbol();
		try {
			final StockOrderResult orderResult = placeStockOrderUseCase.placeOrder(toOrderCommand(context, plan));
			return AutoTradingResult.builder()
				.symbol(symbol)
				.action(plan.action())
				.quantity(plan.quantity())
				.requestId(orderResult.requestId())
				.build();
		} catch (final TradingException exception) {
			return AutoTradingResult.builder()
				.symbol(symbol)
				.action(plan.action())
				.quantity(BigDecimal.ZERO)
				.failureCode(exception.getCode())
				.build();
		}
	}

	/** 주문 계획을 시장가 주문 요청으로 변환합니다. */
	private PlaceStockOrderCommand toOrderCommand(final AutoTradingContext context, final OrderPlan plan) {
		final StockInfo stock = plan.target().stock();
		return new PlaceStockOrderCommand(
			context.account().broker(),
			context.account().accountNumber(),
			context.account().accountSequence(),
			stock.market(),
			new Symbol(stock.symbol()),
			plan.action() == TradingAction.BUY ? OrderSide.BUY : OrderSide.SELL,
			OrderType.MARKET,
			plan.quantity(),
			null,
			stock.currency()
		);
	}

	/** 자동매매 회차 전체에서 공유하는 조회 결과입니다. */
	@Builder
	private record AutoTradingContext(
		ExecuteAutoTradingCommand command,
		TradingAccount account,
		Map<String, StockInfo> stocks,
		Map<String, BigDecimal> prices,
		String macroeconomicSummary
	) {
	}

	/** 자동매매 실행 조건과 조회한 계좌 정보입니다. */
	private record AutoTradingCondition(ExecuteAutoTradingCommand command, TradingAccount account) {
	}

	/** 자동매매에 사용할 계좌의 증권사, 계좌번호, 계좌 일련번호입니다. */
	private record TradingAccount(Broker broker, String accountNumber, int accountSequence) {
	}

	/** 매매 판단 대상 종목 한 건의 보유 정보와 시세입니다. */
	private record TradingTarget(Holding holding, StockInfo stock, BigDecimal lastPrice) {
	}

	/** 실행할 주문의 대상, 방향, 수량입니다. */
	private record OrderPlan(TradingTarget target, TradingAction action, BigDecimal quantity) {
	}
}
