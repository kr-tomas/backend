package kr.ai.tomas.trading.adapter.in.shell;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.shell.ShellInput;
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
	private final ShellInput shellInput;
	private final ShellOutput shellOutput;

	@Command(name = "trading accounts", description = "증권사의 계좌 목록을 조회합니다.")
	public String findAccounts() {
		return shellOutput.print(findAccountsUseCase.findAccounts(new FindAccountsCommand(broker())));
	}

	@Command(name = "trading balance", description = "계좌의 매수 가능 금액을 조회합니다.")
	public String findBalance() {
		return shellOutput.print(findBalanceUseCase.findBalance(
			new FindBalanceCommand(broker(), integer("계좌 순번"), select(Currency.class, "통화"))));
	}

	@Command(name = "trading holdings", description = "계좌의 보유 종목을 조회합니다.")
	public String findHoldings() {
		return shellOutput.print(findHoldingsUseCase.findHoldings(
			new FindHoldingAssetsCommand(broker(), integer("계좌 순번"), shellInput.optional("종목 코드(선택)"))));
	}

	@Command(name = "trading markets", description = "모든 시장의 운영 정보를 조회합니다.")
	public String findMarketSchedules() {
		return shellOutput.print(findMarketScheduleUseCase.findMarketSchedules(localDate("조회일(선택, yyyy-MM-dd)")));
	}

	@Command(name = "trading market", description = "지정한 시장의 운영 정보를 조회합니다.")
	public String findMarketSchedule() {
		return shellOutput.print(findMarketScheduleUseCase.findMarketSchedule(
			new FindMarketScheduleCommand(Market.from(shellInput.select("시장", "KR", "US")),
				localDate("조회일(선택, yyyy-MM-dd)"))));
	}

	@Command(name = "trading prices", description = "여러 종목의 현재가를 조회합니다.")
	public String findPrices() {
		return shellOutput.print(findMarketDataUseCase.findPrices(
			new MarketDataCommand.Prices(symbols(shellInput.required("종목 코드(쉼표 구분)")))));
	}

	@Command(name = "trading candles", description = "종목의 캔들을 조회합니다.")
	public String findCandles() {
		return shellOutput.print(findMarketDataUseCase.findCandles(new MarketDataCommand.Candles(
			new Symbol(shellInput.required("종목 코드")), CandleInterval.from(shellInput.select("캔들 주기",
			List.of(SelectItem.of("1분", "1m"), SelectItem.of("1일", "1d")))),
			integer("조회 개수", "200"), offsetDateTime("기준 일시(선택, ISO-8601)"), booleanValue("수정주가", true))));
	}

	@Command(name = "trading trades", description = "종목의 최근 체결 내역을 조회합니다.")
	public String findTrades() {
		return shellOutput.print(findMarketDataUseCase.findTrades(
			new MarketDataCommand.Trades(new Symbol(shellInput.required("종목 코드")), integer("조회 개수", "50"))));
	}

	@Command(name = "trading orderbook", description = "종목의 호가를 조회합니다.")
	public String findOrderbook() {
		return shellOutput.print(findMarketDataUseCase.findOrderbook(
			new MarketDataCommand.Orderbook(new Symbol(shellInput.required("종목 코드")))));
	}

	@Command(name = "trading price-limits", description = "종목의 가격 제한 정보를 조회합니다.")
	public String findPriceLimits() {
		return shellOutput.print(findMarketDataUseCase.findPriceLimits(
			new MarketDataCommand.PriceLimits(new Symbol(shellInput.required("종목 코드")))));
	}

	@Command(name = "trading stocks", description = "종목 기본 정보를 조회합니다.")
	public String findStocks() {
		return shellOutput.print(findStockUseCase.findStocks(
			new StockCommand.Stocks(symbols(shellInput.required("종목 코드(쉼표 구분)")))));
	}

	@Command(name = "trading stocks-all", description = "시장 종목 전체를 조회합니다.")
	public String findAllStocks() {
		return shellOutput.print(findStockUseCase.findAllStocks(
			new StockCommand.AllStocks(select(StockMarket.class, "거래소"), select(StockStatus.class, "상장 상태"),
				optionalSelect(SecurityType.class, "증권 종류"), optionalBoolean("보통주 여부"))));
	}

	@Command(name = "trading warnings", description = "종목 투자 유의 정보를 조회합니다.")
	public String findWarnings() {
		return shellOutput.print(findStockUseCase.findWarnings(
			new StockCommand.Warnings(new Symbol(shellInput.required("종목 코드")))));
	}

	@Command(name = "trading orders", description = "주문 목록을 조회합니다.")
	public String findOrders() {
		final String symbol = blankToNull(shellInput.optional("종목 코드(선택)"));
		return shellOutput.print(findStockOrderUseCase.findOrders(FindStockOrderCommand.Orders.builder()
			.broker(broker())
			.accountNumber(shellInput.required("계좌번호"))
			.accountSequence(integer("계좌 순번"))
			.status(select(FindStockOrderCommand.OrderLifecycle.class, "주문 범위"))
			.symbol(symbol == null ? null : new Symbol(symbol))
			.from(localDate("시작일(선택, yyyy-MM-dd)"))
			.to(localDate("종료일(선택, yyyy-MM-dd)"))
			.market(optionalSelect(StockMarket.class, "거래소"))
			.side(optionalSelect(OrderSide.class, "매수/매도"))
			.orderStatus(optionalSelect(BrokerOrderStatus.class, "주문 상태"))
			.cursor(blankToNull(shellInput.optional("커서(선택)")))
			.limit(integer("조회 개수", "20"))
			.build()));
	}

	@Command(name = "trading order", description = "주문 상세를 조회합니다.")
	public String findOrder() {
		return shellOutput.print(findStockOrderUseCase.findOrder(FindStockOrderCommand.Order.builder()
			.broker(broker()).accountNumber(shellInput.required("계좌번호")).accountSequence(integer("계좌 순번"))
			.brokerOrderId(shellInput.required("주문 ID")).build()));
	}

	@Command(name = "trading order-place", description = "주식 주문을 접수합니다.")
	public String placeOrder() {
		return shellOutput.print(placeStockOrderUseCase.placeOrder(new PlaceStockOrderCommand(broker(),
			shellInput.required("계좌번호"), integer("계좌 순번"), select(StockMarket.class, "거래소"),
			new Symbol(shellInput.required("종목 코드")), select(OrderSide.class, "매수/매도"),
			select(OrderType.class, "주문 유형"), decimal("수량"), optionalDecimal("가격(시장가 주문은 생략)"),
			select(Currency.class, "통화"))));
	}

	@Command(name = "trading order-amend", description = "주식 주문을 정정합니다.")
	public String amendOrder() {
		return shellOutput.print(amendStockOrderUseCase.amendOrder(new AmendStockOrderCommand(broker(),
			integer("계좌 순번"), shellInput.required("주문 ID"), select(OrderType.class, "주문 유형"),
			decimal("수량"), optionalDecimal("가격(시장가 주문은 생략)"))));
	}

	@Command(name = "trading order-cancel", description = "주식 주문을 취소합니다.")
	public String cancelOrder() {
		return shellOutput.print(cancelStockOrderUseCase.cancelOrder(
			new CancelStockOrderCommand(broker(), integer("계좌 순번"), shellInput.required("주문 ID"), decimal("수량"))));
	}

	private java.util.List<Symbol> symbols(final String symbols) {
		return Arrays.stream(symbols.split(",")).map(String::trim).filter(value -> !value.isEmpty())
			.map(Symbol::new).toList();
	}

	private String blankToNull(final String value) {
		return value == null || value.isBlank() ? null : value;
	}

	private Broker broker() {
		return Broker.from(shellInput.select("증권사", "TOSS"));
	}

	private int integer(final String label) {
		return Integer.parseInt(shellInput.required(label));
	}

	private int integer(final String label, final String defaultValue) {
		return Integer.parseInt(shellInput.defaulted(label, defaultValue));
	}

	private BigDecimal decimal(final String label) {
		return new BigDecimal(shellInput.required(label));
	}

	private BigDecimal optionalDecimal(final String label) {
		final String value = blankToNull(shellInput.optional(label));
		return value == null ? null : new BigDecimal(value);
	}

	private LocalDate localDate(final String label) {
		final String value = blankToNull(shellInput.optional(label));
		return value == null ? null : LocalDate.parse(value);
	}

	private OffsetDateTime offsetDateTime(final String label) {
		final String value = blankToNull(shellInput.optional(label));
		return value == null ? null : OffsetDateTime.parse(value);
	}

	private boolean booleanValue(final String label, final boolean defaultValue) {
		return Boolean.parseBoolean(shellInput.select(label, defaultValue ? "true" : "false",
			defaultValue ? "false" : "true"));
	}

	private Boolean optionalBoolean(final String label) {
		final String value = shellInput.select(label, List.of(
			SelectItem.of("전체", ""), SelectItem.of("true", "true"), SelectItem.of("false", "false")));
		return value.isBlank() ? null : Boolean.valueOf(value);
	}

	private <T extends Enum<T>> T select(final Class<T> type, final String label) {
		return Enum.valueOf(type, shellInput.select(label, Arrays.stream(type.getEnumConstants())
			.map(Enum::name).toArray(String[]::new)));
	}

	private <T extends Enum<T>> T optionalSelect(final Class<T> type, final String label) {
		final List<SelectItem> items = new java.util.ArrayList<>();
		items.add(SelectItem.of("전체", ""));
		Arrays.stream(type.getEnumConstants()).map(Enum::name)
			.map(value -> SelectItem.of(value, value)).forEach(items::add);
		final String value = shellInput.select(label, items);
		return value.isBlank() ? null : Enum.valueOf(type, value);
	}
}
