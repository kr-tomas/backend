package kr.ai.tomas.analysis.adapter.out.fearandgreedindex;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.analysis.domain.FearAndGreedIndex;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class FearAndGreedIndexAdapterTest {
	@Mock
	private CnnClient cnnClient;
	@InjectMocks
	private FearAndGreedIndexAdapter fearAndGreedIndexAdapter;

	/**
	 * CNN 응답을 공포·탐욕 지수 도메인 객체로 변환하여 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("CNN 공포·탐욕 지수를 반환한다")
	void CNN_공포_탐욕_지수를_반환한다() {
		/* given */
		CnnFearAndGreedIndexResponse response = mock(CnnFearAndGreedIndexResponse.class);
		FearAndGreedIndex expected = mock(FearAndGreedIndex.class);
		when(cnnClient.findFearAndGreedIndex()).thenReturn(response);
		when(response.toDomain()).thenReturn(expected);
		log.info("CNN 공포·탐욕 지수 Adapter를 테스트합니다.");

		/* when */
		FearAndGreedIndex actual = fearAndGreedIndexAdapter.findFearAndGreedIndex();

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(cnnClient).findFearAndGreedIndex();
		verify(response).toDomain();
		log.info("CNN 공포·탐욕 지수 Adapter 결과를 검증했습니다. resultType={}",
			actual.getClass().getSimpleName());
	}
}
