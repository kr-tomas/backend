package kr.ai.tomas.analysis.application.port.in;

import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;

public interface FindFearAndGreedIndexUseCase {
	/**
	 * 현재 시장의 공포·탐욕 지수를 조회합니다.
	 *
	 * @return 현재 공포·탐욕 지수 조회 결과
	 */
	FearAndGreedIndexResult findFearAndGreedIndex();
}
