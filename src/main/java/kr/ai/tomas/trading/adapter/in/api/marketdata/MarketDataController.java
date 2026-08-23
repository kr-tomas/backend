package kr.ai.tomas.trading.adapter.in.api.marketdata;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.port.in.FindMarketDataUseCase;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.CandleInterval;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trading/market-data")
@Adapter(type = AdapterType.IN)
public class MarketDataController {
	private final FindMarketDataUseCase findMarketDataUseCase;

	@GetMapping("/prices")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MarketDataResponse.Prices> findPrices(
		@RequestParam final List<String> symbols
	) {
		final MarketDataCommand.Prices command = new MarketDataCommand.Prices(symbols.stream()
			.map(Symbol::new)
			.toList());
		return ResponseEntity.ok(MarketDataResponse.Prices.from(findMarketDataUseCase.findPrices(command)));
	}

	@GetMapping("/candles/{symbol}")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MarketDataResponse.Candles> findCandles(
		@PathVariable final String symbol,
		@RequestParam final String interval,
		@RequestParam(defaultValue = "200") final int count,
		@RequestParam(required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final OffsetDateTime before,
		@RequestParam(defaultValue = "true") final boolean adjusted
	) {
		final MarketDataCommand.Candles command = new MarketDataCommand.Candles(
			new Symbol(symbol), CandleInterval.from(interval), count, before, adjusted);
		return ResponseEntity.ok(MarketDataResponse.Candles.from(findMarketDataUseCase.findCandles(command)));
	}

	@GetMapping("/trades/{symbol}")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MarketDataResponse.Trades> findTrades(
		@PathVariable final String symbol,
		@RequestParam(defaultValue = "50") final int count
	) {
		final MarketDataCommand.Trades command = new MarketDataCommand.Trades(new Symbol(symbol), count);
		return ResponseEntity.ok(MarketDataResponse.Trades.from(findMarketDataUseCase.findTrades(command)));
	}

	@GetMapping("/orderbook/{symbol}")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MarketDataResponse.Orderbook> findOrderbook(@PathVariable final String symbol) {
		final MarketDataCommand.Orderbook command = new MarketDataCommand.Orderbook(new Symbol(symbol));
		return ResponseEntity.ok(MarketDataResponse.Orderbook.from(findMarketDataUseCase.findOrderbook(command)));
	}

	@GetMapping("/price-limits/{symbol}")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MarketDataResponse.PriceLimits> findPriceLimits(@PathVariable final String symbol) {
		final MarketDataCommand.PriceLimits command = new MarketDataCommand.PriceLimits(new Symbol(symbol));
		return ResponseEntity.ok(MarketDataResponse.PriceLimits.from(findMarketDataUseCase.findPriceLimits(command)));
	}
}
