package kr.ai.tomas.trading.adapter.in.api.account;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.RequiredArgsConstructor;

@Profile("local")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/account")
@Adapter(type = AdapterType.IN)
public class HoldingsController {
	private final FindHoldingsUseCase findHoldingsUseCase;

	/**
	 * 브로커 계좌의 보유 주식과 합산 평가 정보를 조회합니다.
	 *
	 * @param broker 조회할 브로커
	 * @param accountSequence 조회할 계좌 순번
	 * @param symbol 선택적으로 조회할 종목 심볼
	 * @return 보유 주식과 합산 평가 정보
	 */
	@GetMapping("/holdings")
	public ResponseEntity<HoldingsResponse> findHoldings(
		@RequestParam final String broker,
		@RequestParam @Positive final int accountSequence,
		@RequestParam(required = false)
		@Pattern(regexp = "^[A-Za-z0-9.\\-]+$") final String symbol
	) {
		FindHoldingAssetsCommand command = new FindHoldingAssetsCommand(
			Broker.from(broker),
			accountSequence,
			symbol
		);
		HoldingAssetsResult result = findHoldingsUseCase.findHoldings(command);
		return ResponseEntity.ok(HoldingsResponse.from(result));
	}
}
