package kr.ai.tomas.analysis.application.service;

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.port.out.FearAndGreedIndexPort;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.analysis.domain.FearAndGreedIndex;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FindFearAndGreedIndexService implements FindFearAndGreedIndexUseCase {
	private final FearAndGreedIndexPort fearAndGreedIndexPort;

	/**
	 * 외부 포트를 통해 현재 공포·탐욕 지수를 조회합니다.
	 *
	 * @return 현재 공포·탐욕 지수 조회 결과
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.REQUIRED)
	public FearAndGreedIndexResult findFearAndGreedIndex() {
		FearAndGreedIndex index = fearAndGreedIndexPort.findFearAndGreedIndex();
		return FearAndGreedIndexResult.from(index);
	}
}
