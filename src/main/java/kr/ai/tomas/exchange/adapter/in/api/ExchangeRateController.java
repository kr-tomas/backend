package kr.ai.tomas.exchange.adapter.in.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.exchange.application.port.in.FindExchangeRateUseCase;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/exchange-rates")
@Adapter(type = AdapterType.IN)
public class ExchangeRateController {
	private final FindExchangeRateUseCase findExchangeRateUseCase;

	/** 기준 통화를 상대 통화로 환산한 최신 환율을 반환합니다. */
	@GetMapping
	@EventTracked(serviceCode = EventServiceCode.EXCHANGE, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<ExchangeRateResponse> findExchangeRate(@ModelAttribute final ExchangeRateRequest request) {
		return ResponseEntity.ok(ExchangeRateResponse.from(findExchangeRateUseCase.findExchangeRate(
			request.toCommand())));
	}
}
