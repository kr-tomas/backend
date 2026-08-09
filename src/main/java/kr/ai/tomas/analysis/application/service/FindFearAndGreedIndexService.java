package kr.ai.tomas.analysis.application.service;

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.port.out.FearAndGreedIndexPort;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.analysis.domain.FearAndGreedIndex;
import kr.ai.tomas.common.annotation.UseCase;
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
	public FearAndGreedIndexResult findFearAndGreedIndex() {
		FearAndGreedIndex index = fearAndGreedIndexPort.findFearAndGreedIndex();
		return FearAndGreedIndexResult.from(index);
	}
}
