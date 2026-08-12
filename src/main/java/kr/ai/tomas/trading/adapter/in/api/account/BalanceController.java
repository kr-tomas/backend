package kr.ai.tomas.trading.adapter.in.api.account;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.result.BalanceResult;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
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
	 * @param request 잔액 조회 조건
	 * @return 브로커와 통화 및 매수 가능 금액
	 */
	@GetMapping("/balance")
	public ResponseEntity<BalanceResponse> findBalance(@Valid @ModelAttribute final BalanceRequest request) {
		BalanceResult result = findBalanceUseCase.findBalance(request.toCommand());
		return ResponseEntity.ok(BalanceResponse.from(result));
	}
}
