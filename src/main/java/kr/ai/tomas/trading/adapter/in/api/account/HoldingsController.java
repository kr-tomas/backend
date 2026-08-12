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
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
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
	 * @param request 보유 종목 조회 조건
	 * @return 보유 주식과 합산 평가 정보
	 */
	@GetMapping("/holdings")
	public ResponseEntity<HoldingsResponse> findHoldings(@Valid @ModelAttribute final HoldingsRequest request) {
		HoldingAssetsResult result = findHoldingsUseCase.findHoldings(request.toCommand());
		return ResponseEntity.ok(HoldingsResponse.from(result));
	}
}
