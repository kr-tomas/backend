package kr.ai.tomas.trading.adapter.in.shell;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.trading.application.command.AmendStockOrderCommand;
import kr.ai.tomas.trading.application.command.CancelStockOrderCommand;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.command.PlaceStockOrderCommand;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.port.in.AmendStockOrderUseCase;
import kr.ai.tomas.trading.application.port.in.CancelStockOrderUseCase;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketDataUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.port.in.FindStockOrderUseCase;
import kr.ai.tomas.trading.application.port.in.FindStockUseCase;
import kr.ai.tomas.trading.application.port.in.PlaceStockOrderUseCase;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.CandleInterval;
import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class TradingShell {
	private final FindAccountsUseCase findAccountsUseCase;
	private final FindBalanceUseCase findBalanceUseCase;
	private final FindHoldingsUseCase findHoldingsUseCase;
	private final FindMarketScheduleUseCase findMarketScheduleUseCase;
	private final FindMarketDataUseCase findMarketDataUseCase;
	private final FindStockUseCase findStockUseCase;
	private final FindStockOrderUseCase findStockOrderUseCase;
	private final PlaceStockOrderUseCase placeStockOrderUseCase;
	private final AmendStockOrderUseCase amendStockOrderUseCase;
	private final CancelStockOrderUseCase cancelStockOrderUseCase;
	private final ShellOutput shellOutput;

	@Command(name = "trading accounts", description = "증권사의 계좌 목록을 조회합니다.")
	public String findAccounts(@Option(longName = "broker", defaultValue = "TOSS") final String broker) {
		return shellOutput.print(findAccountsUseCase.findAccounts(new FindAccountsCommand(Broker.from(broker))));
	}

	@Command(name = "trading balance", description = "계좌의 매수 가능 금액을 조회합니다.")
	public String findBalance(
		@Option(longName = "broker", defaultValue = "TOSS") final String broker,
		@Option(longName = "account-sequence", required = true) final int accountSequence,
		@Option(longName = "currency", required = true) final Currency currency
	) {
		return shellOutput.print(findBalanceUseCase.findBalance(
			new FindBalanceCommand(Broker.from(broker), accountSequence, currency)));
	}

	@Command(name = "trading holdings", description = "계좌의 보유 종목을 조회합니다.")
	public String findHoldings(
		@Option(longName = "broker", defaultValue = "TOSS") final String broker,
		@Option(longName = "account-sequence", required = true) final int accountSequence,
		@Option(longName = "symbol") final String symbol
	) {
		return shellOutput.print(findHoldingsUseCase.findHoldings(
			new FindHoldingAssetsCommand(Broker.from(broker), accountSequence, symbol)));
	}

	@Command(name = "trading markets", description = "모든 시장의 운영 정보를 조회합니다.")
	public String findMarketSchedules(@Option(longName = "date") final LocalDate date) {
		return shellOutput.print(findMarketScheduleUseCase.findMarketSchedules(date));
	}

	@Command(name = "trading market", description = "지정한 시장의 운영 정보를 조회합니다.")
	public String findMarketSchedule(
		@Option(longName = "market", required = true) final String market,
		@Option(longName = "date") final LocalDate date
	) {
		return shellOutput.print(findMarketScheduleUseCase.findMarketSchedule(
			new FindMarketScheduleCommand(Market.from(market), date)));
	}

	@Command(name = "trading prices", description = "여러 종목의 현재가를 조회합니다.")
	public String findPrices(@Option(longName = "symbols", required = true) final String symbols) {
		return shellOutput.print(findMarketDataUseCase.findPrices(
			new MarketDataCommand.Prices(symbols(symbols))));
	}

	@Command(name = "trading candles", description = "종목의 캔들을 조회합니다.")
	public String findCandles(
		@Option(longName = "symbol", required = true) final String symbol,
		@Option(longName = "interval", required = true) final String interval,
		@Option(longName = "count", defaultValue = "200") final int count,
		@Option(longName = "before") final OffsetDateTime before,
		@Option(longName = "adjusted", defaultValue = "true") final boolean adjusted
	) {
		return shellOutput.print(findMarketDataUseCase.findCandles(new MarketDataCommand.Candles(
			new Symbol(symbol), CandleInterval.from(interval), count, before, adjusted)));
	}

	@Command(name = "trading trades", description = "종목의 최근 체결 내역을 조회합니다.")
	public String findTrades(
		@Option(longName = "symbol", required = true) final String symbol,
		@Option(longName = "count", defaultValue = "50") final int count
	) {
		return shellOutput.print(findMarketDataUseCase.findTrades(
			new MarketDataCommand.Trades(new Symbol(symbol), count)));
	}

	@Command(name = "trading orderbook", description = "종목의 호가를 조회합니다.")
	public String findOrderbook(@Option(longName = "symbol", required = true) final String symbol) {
		return shellOutput.print(findMarketDataUseCase.findOrderbook(
			new MarketDataCommand.Orderbook(new Symbol(symbol))));
	}

	@Command(name = "trading price-limits", description = "종목의 가격 제한 정보를 조회합니다.")
	public String findPriceLimits(@Option(longName = "symbol", required = true) final String symbol) {
		return shellOutput.print(findMarketDataUseCase.findPriceLimits(
			new MarketDataCommand.PriceLimits(new Symbol(symbol))));
	}

	@Command(name = "trading stocks", description = "종목 기본 정보를 조회합니다.")
	public String findStocks(@Option(longName = "symbols", required = true) final String symbols) {
		return shellOutput.print(findStockUseCase.findStocks(new StockCommand.Stocks(symbols(symbols))));
	}

	@Command(name = "trading stocks-all", description = "시장 종목 전체를 조회합니다.")
	public String findAllStocks(
		@Option(longName = "market", required = true) final StockMarket market,
		@Option(longName = "status", defaultValue = "ACTIVE") final StockStatus status,
		@Option(longName = "security-type") final SecurityType securityType,
		@Option(longName = "common-share") final Boolean commonShare
	) {
		return shellOutput.print(findStockUseCase.findAllStocks(
			new StockCommand.AllStocks(market, status, securityType, commonShare)));
	}

	@Command(name = "trading warnings", description = "종목 투자 유의 정보를 조회합니다.")
	public String findWarnings(@Option(longName = "symbol", required = true) final String symbol) {
		return shellOutput.print(findStockUseCase.findWarnings(new StockCommand.Warnings(new Symbol(symbol))));
	}

	@Command(name = "trading orders", description = "주문 목록을 조회합니다.")
	public String findOrders(
		@Option(longName = "broker", defaultValue = "TOSS") final String broker,
		@Option(longName = "account-number", required = true) final String accountNumber,
		@Option(longName = "account-sequence", required = true) final int accountSequence,
		@Option(longName = "status", required = true) final FindStockOrderCommand.OrderLifecycle status,
		@Option(longName = "symbol") final String symbol,
		@Option(longName = "from") final LocalDate from,
		@Option(longName = "to") final LocalDate to,
		@Option(longName = "market") final StockMarket market,
		@Option(longName = "side") final OrderSide side,
		@Option(longName = "order-status") final BrokerOrderStatus orderStatus,
		@Option(longName = "cursor") final String cursor,
		@Option(longName = "limit", defaultValue = "20") final int limit
	) {
		return shellOutput.print(findStockOrderUseCase.findOrders(FindStockOrderCommand.Orders.builder()
			.broker(Broker.from(broker)).accountNumber(accountNumber).accountSequence(accountSequence)
			.status(status).symbol(blankToNull(symbol) == null ? null : new Symbol(symbol)).from(from).to(to)
			.market(market).side(side).orderStatus(orderStatus).cursor(blankToNull(cursor)).limit(limit).build()));
	}

	@Command(name = "trading order", description = "주문 상세를 조회합니다.")
	public String findOrder(
		@Option(longName = "broker", defaultValue = "TOSS") final String broker,
		@Option(longName = "account-number", required = true) final String accountNumber,
		@Option(longName = "account-sequence", required = true) final int accountSequence,
		@Option(longName = "order-id", required = true) final String orderId
	) {
		return shellOutput.print(findStockOrderUseCase.findOrder(FindStockOrderCommand.Order.builder()
			.broker(Broker.from(broker)).accountNumber(accountNumber).accountSequence(accountSequence)
			.brokerOrderId(orderId).build()));
	}

	@Command(name = "trading order-place", description = "주식 주문을 접수합니다.")
	public String placeOrder(
		@Option(longName = "broker", defaultValue = "TOSS") final String broker,
		@Option(longName = "account-number", required = true) final String accountNumber,
		@Option(longName = "account-sequence", required = true) final int accountSequence,
		@Option(longName = "market", required = true) final StockMarket market,
		@Option(longName = "symbol", required = true) final String symbol,
		@Option(longName = "side", required = true) final OrderSide side,
		@Option(longName = "order-type", required = true) final OrderType orderType,
		@Option(longName = "quantity", required = true) final BigDecimal quantity,
		@Option(longName = "price") final BigDecimal price,
		@Option(longName = "currency", required = true) final Currency currency
	) {
		return shellOutput.print(placeStockOrderUseCase.placeOrder(new PlaceStockOrderCommand(Broker.from(broker),
			accountNumber, accountSequence, market, new Symbol(symbol), side, orderType, quantity, price, currency)));
	}

	@Command(name = "trading order-amend", description = "주식 주문을 정정합니다.")
	public String amendOrder(
		@Option(longName = "broker", defaultValue = "TOSS") final String broker,
		@Option(longName = "account-sequence", required = true) final int accountSequence,
		@Option(longName = "order-id", required = true) final String orderId,
		@Option(longName = "order-type", required = true) final OrderType orderType,
		@Option(longName = "quantity", required = true) final BigDecimal quantity,
		@Option(longName = "price") final BigDecimal price
	) {
		return shellOutput.print(amendStockOrderUseCase.amendOrder(new AmendStockOrderCommand(Broker.from(broker),
			accountSequence, orderId, orderType, quantity, price)));
	}

	@Command(name = "trading order-cancel", description = "주식 주문을 취소합니다.")
	public String cancelOrder(
		@Option(longName = "broker", defaultValue = "TOSS") final String broker,
		@Option(longName = "account-sequence", required = true) final int accountSequence,
		@Option(longName = "order-id", required = true) final String orderId,
		@Option(longName = "quantity", required = true) final BigDecimal quantity
	) {
		return shellOutput.print(cancelStockOrderUseCase.cancelOrder(
			new CancelStockOrderCommand(Broker.from(broker), accountSequence, orderId, quantity)));
	}

	private java.util.List<Symbol> symbols(final String symbols) {
		return Arrays.stream(symbols.split(",")).map(String::trim).filter(value -> !value.isEmpty())
			.map(Symbol::new).toList();
	}

	private String blankToNull(final String value) {
		return value == null || value.isBlank() ? null : value;
	}
}
