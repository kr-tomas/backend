package kr.ai.tomas.analysis.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarketSentimentTest {
	/**
	 * 외부 시장 심리 문자열을 도메인 타입으로 정규화하는지 검증합니다.
	 */
	@Test
	@DisplayName("시장 심리 문자열을 도메인 타입으로 변환한다")
	void 시장_심리_문자열을_도메인_타입으로_변환한다() {
		/* given */
		String value = " extreme fear ";
		log.info("시장 심리 문자열 변환을 테스트합니다. input={}", value);

		/* when */
		MarketSentiment actual = MarketSentiment.from(value);

		/* then */
		assertThat(actual).isEqualTo(MarketSentiment.EXTREME_FEAR);
		log.info("시장 심리 문자열 변환 결과입니다. sentiment={}", actual);
	}
}
