package kr.ai.tomas.analysis.application.port.out;

import kr.ai.tomas.analysis.domain.FearAndGreedIndex;

public interface FearAndGreedIndexPort {
	/**
	 * 현재 시장의 공포·탐욕 지수를 조회합니다.
	 *
	 * @return 현재 공포·탐욕 지수
	 */
	FearAndGreedIndex findFearAndGreedIndex();
}
