package kr.ai.tomas.exchange.adapter.in.api;

import java.math.BigDecimal;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.format.Currency;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.in.FindExchangeRateUseCase;
import lombok.RequiredArgsConstructor;

@Profile("local")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/exchange-rates")
@Adapter(type = AdapterType.IN)
public class ExchangeRateController {
	private final FindExchangeRateUseCase findExchangeRateUseCase;

	/** 기준 통화를 상대 통화로 환산한 최신 환율을 반환합니다. */
	@GetMapping
	public ResponseEntity<ExchangeRateResponse> findExchangeRate(
		@RequestParam(defaultValue = "USD") final Currency baseCurrency,
		@RequestParam(defaultValue = "KRW") final Currency quoteCurrency,
		@RequestParam(defaultValue = "1") final BigDecimal amount
	) {
		return ResponseEntity.ok(ExchangeRateResponse.from(findExchangeRateUseCase.findExchangeRate(
			new FindExchangeRateCommand(baseCurrency, quoteCurrency, amount))));
	}
}
