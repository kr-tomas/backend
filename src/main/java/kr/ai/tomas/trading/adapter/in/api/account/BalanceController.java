package kr.ai.tomas.trading.adapter.in.api.account;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Positive;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;
import lombok.RequiredArgsConstructor;

@Profile("local")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/account")
@Adapter(type = AdapterType.IN)
public class BalanceController {
	private final FindBalanceUseCase findBalanceUseCase;

	/**
	 * 브로커 계좌의 통화별 매수 가능 금액을 조회합니다.
	 *
	 * @param broker 조회할 브로커
	 * @param accountSequence 조회할 계좌 순번
	 * @param currency 조회할 통화
	 * @return 브로커와 통화 및 매수 가능 금액
	 */
	@GetMapping("/balance")
	public ResponseEntity<BalanceResponse> findBalance(
		@RequestParam final String broker,
		@RequestParam @Positive final int accountSequence,
		@RequestParam final Currency currency
	) {
		FindBalanceCommand command = new FindBalanceCommand(
			Broker.from(broker),
			accountSequence,
			currency
		);
		BalanceResult result = findBalanceUseCase.findBalance(command);
		return ResponseEntity.ok(BalanceResponse.from(result));
	}
}
