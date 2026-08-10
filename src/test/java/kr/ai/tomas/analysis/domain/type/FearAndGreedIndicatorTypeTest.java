package kr.ai.tomas.analysis.domain.type;

import static org.assertj.core.api.Assertions.*;

import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lombok.extern.slf4j.Slf4j;

@Slf4j
class FearAndGreedIndicatorTypeTest {
	/**
	 * 모든 공포·탐욕 세부 지표가 API 이름과 설명을 가지는지 검증합니다.
	 */
	@Test
	@DisplayName("모든 세부 지표는 이름과 설명을 가진다")
	void 모든_세부_지표는_이름과_설명을_가진다() {
		/* given */
		FearAndGreedIndicatorType[] indicatorTypes = FearAndGreedIndicatorType.values();
		log.info("공포·탐욕 세부 지표 메타데이터를 테스트합니다. indicatorCount={}", indicatorTypes.length);

		/* when */
		long describedIndicatorCount = Arrays.stream(indicatorTypes)
			.filter(type -> !type.getEnName().isBlank())
			.filter(type -> !type.getDescription().isBlank())
			.count();

		/* then */
		assertThat(indicatorTypes).hasSize(8);
		assertThat(describedIndicatorCount).isEqualTo(indicatorTypes.length);
		assertThat(FearAndGreedIndicatorType.MARKET_MOMENTUM_SP500.getEnName())
			.isEqualTo("Market Momentum S&P500");
		assertThat(FearAndGreedIndicatorType.JUNK_BOND_DEMAND.getDescription())
			.contains("스프레드");
		log.info("모든 공포·탐욕 세부 지표의 이름과 설명을 검증했습니다. describedCount={}",
			describedIndicatorCount);
	}
}
