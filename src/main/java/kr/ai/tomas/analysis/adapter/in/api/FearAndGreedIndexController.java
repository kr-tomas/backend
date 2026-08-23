package kr.ai.tomas.analysis.adapter.in.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/analysis")
@Adapter(type = AdapterType.IN)
public class FearAndGreedIndexController {
	private final FindFearAndGreedIndexUseCase findFearAndGreedIndexUseCase;

	/**
	 * CNN에서 조회한 현재 공포·탐욕 지수를 반환합니다.
	 *
	 * @return 현재 공포·탐욕 지수
	 */
	@GetMapping("/fear-and-greed-index")
	@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<FearAndGreedIndexResponse> findFearAndGreedIndex() {
		FearAndGreedIndexResult result = findFearAndGreedIndexUseCase.findFearAndGreedIndex();
		return ResponseEntity.ok(FearAndGreedIndexResponse.from(result));
	}
}
