package kr.ai.tomas.trading.adapter.in.api.order;

import static org.springframework.http.HttpStatus.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.application.port.in.PlaceStockOrderUseCase;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trading/orders")
@Adapter(type = AdapterType.IN)
public class StockOrderController {
	private final PlaceStockOrderUseCase placeStockOrderUseCase;

	@PostMapping
	public ResponseEntity<PlaceStockOrderResponse> placeOrder(@RequestBody final PlaceStockOrderRequest request) {
		return ResponseEntity.status(ACCEPTED)
			.body(PlaceStockOrderResponse.from(placeStockOrderUseCase.placeOrder(request.toCommand())));
	}
}
