package kr.ai.tomas.analysis.adapter.out.fearandgreedindex;

import kr.ai.tomas.analysis.application.port.out.FearAndGreedIndexPort;
import kr.ai.tomas.analysis.domain.FearAndGreedIndex;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class FearAndGreedIndexAdapter implements FearAndGreedIndexPort {
	private final CnnClient cnnClient;

	/**
	 * CNN에서 현재 공포·탐욕 지수를 조회하여 도메인 객체로 변환합니다.
	 *
	 * @return 현재 공포·탐욕 지수
	 */
	@Override
	public FearAndGreedIndex findFearAndGreedIndex() {
		CnnFearAndGreedIndexResponse response = cnnClient.findFearAndGreedIndex();
		return response.toDomain();
	}
}
