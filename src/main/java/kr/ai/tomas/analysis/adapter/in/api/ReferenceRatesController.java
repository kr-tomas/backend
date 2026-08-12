package kr.ai.tomas.analysis.adapter.in.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.analysis.application.port.in.FindReferenceRatesUseCase;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/analysis")
@Adapter(type = AdapterType.IN)
public class ReferenceRatesController {
	private final FindReferenceRatesUseCase findReferenceRatesUseCase;

	/**
	 * 뉴욕 연준에서 조회한 최신 미국 기준금리를 반환합니다.
	 *
	 * @return 최신 기준금리 API 응답
	 */
	@GetMapping("/reference-rates")
	public ResponseEntity<ReferenceRatesResponse> findReferenceRates() {
		final ReferenceRatesResult result = findReferenceRatesUseCase.findReferenceRates();
		return ResponseEntity.ok(ReferenceRatesResponse.from(result));
	}
}
