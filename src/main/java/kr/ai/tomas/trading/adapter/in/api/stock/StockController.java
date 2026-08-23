package kr.ai.tomas.trading.adapter.in.api.stock;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.port.in.FindStockUseCase;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trading/stocks")
@Adapter(type = AdapterType.IN)
public class StockController {
	private final FindStockUseCase findStockUseCase;

	@GetMapping
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<StockResponse.Stocks> findStocks(@RequestParam final List<String> symbols) {
		final StockCommand.Stocks command = new StockCommand.Stocks(symbols.stream().map(Symbol::new).toList());
		return ResponseEntity.ok(StockResponse.Stocks.from(findStockUseCase.findStocks(command)));
	}

	@GetMapping("/all")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<StockResponse.AllStocks> findAllStocks(
		@RequestParam final StockMarket market,
		@RequestParam(defaultValue = "ACTIVE") final StockStatus status,
		@RequestParam(required = false) final SecurityType securityType,
		@RequestParam(required = false) final Boolean commonShare
	) {
		final StockCommand.AllStocks command = new StockCommand.AllStocks(market, status, securityType, commonShare);
		return ResponseEntity.ok(StockResponse.AllStocks.from(findStockUseCase.findAllStocks(command)));
	}

	@GetMapping("/{symbol}/warnings")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<StockResponse.Warnings> findWarnings(@PathVariable final String symbol) {
		final StockCommand.Warnings command = new StockCommand.Warnings(new Symbol(symbol));
		return ResponseEntity.ok(StockResponse.Warnings.from(findStockUseCase.findWarnings(command)));
	}
}
