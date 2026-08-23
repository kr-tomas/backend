package kr.ai.tomas.trading.adapter.in.api.order;

import static org.springframework.http.HttpStatus.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.port.in.AmendStockOrderUseCase;
import kr.ai.tomas.trading.application.port.in.CancelStockOrderUseCase;
import kr.ai.tomas.trading.application.port.in.FindStockOrderUseCase;
import kr.ai.tomas.trading.application.port.in.PlaceStockOrderUseCase;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trading/orders")
@Adapter(type = AdapterType.IN)
public class StockOrderController {
	private final PlaceStockOrderUseCase placeStockOrderUseCase;
	private final AmendStockOrderUseCase amendStockOrderUseCase;
	private final CancelStockOrderUseCase cancelStockOrderUseCase;
	private final FindStockOrderUseCase findStockOrderUseCase;

	@GetMapping
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<StockOrderQueryResponse.Orders> findOrders(
		@ModelAttribute final FindStockOrdersRequest request
	) {
		return ResponseEntity.ok(
			StockOrderQueryResponse.Orders.from(findStockOrderUseCase.findOrders(request.toCommand())));
	}

	@GetMapping("/{orderId}")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<StockOrderQueryResponse.Order> findOrder(
		@PathVariable final String orderId,
		@ModelAttribute final FindStockOrderRequest request
	) {
		return ResponseEntity.ok(
			StockOrderQueryResponse.Order.from(findStockOrderUseCase.findOrder(request.toCommand(orderId))));
	}

	@PostMapping
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<PlaceStockOrderResponse> placeOrder(@RequestBody final PlaceStockOrderRequest request) {
		return ResponseEntity.status(ACCEPTED)
			.body(PlaceStockOrderResponse.from(placeStockOrderUseCase.placeOrder(request.toCommand())));
	}

	@PostMapping("/{orderId}/amendments")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<AmendStockOrderResponse> amendOrder(
		@PathVariable final String orderId,
		@RequestBody final AmendStockOrderRequest request
	) {
		return ResponseEntity.status(ACCEPTED)
			.body(AmendStockOrderResponse.from(amendStockOrderUseCase.amendOrder(request.toCommand(orderId))));
	}

	@PostMapping("/{orderId}/cancellations")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<CancelStockOrderResponse> cancelOrder(
		@PathVariable final String orderId,
		@RequestBody final CancelStockOrderRequest request
	) {
		return ResponseEntity.status(ACCEPTED)
			.body(CancelStockOrderResponse.from(cancelStockOrderUseCase.cancelOrder(request.toCommand(orderId))));
	}
}
