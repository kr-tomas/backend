package kr.ai.tomas.trading.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarketStatusTest {

	/**
	 * 거래 세션이 같은 이름의 시장 상태로 변환되는지 검증합니다.
	 *
	 * @param sessionType 변환할 거래 세션
	 */
	@ParameterizedTest
	@EnumSource(MarketSessionType.class)
	void 거래_세션을_변환하면_같은_이름의_시장_상태를_반환한다(final MarketSessionType sessionType) {
		/* given */
		log.info("거래 세션 변환을 테스트합니다. sessionType={}", sessionType);

		/* when */
		final MarketStatus status = MarketStatus.from(sessionType);

		/* then */
		assertThat(status.name()).isEqualTo(sessionType.name());
		assertThat(status.tradable()).isTrue();
	}

	/**
	 * 폐장과 휴장 상태에서는 주문을 접수할 수 없는지 검증합니다.
	 */
	@Test
	void 폐장이거나_휴장이면_주문을_접수할_수_없다() {
		/* given */
		log.info("폐장·휴장 상태의 주문 가능 여부를 테스트합니다.");

		/* when */
		/* then */
		assertThat(MarketStatus.CLOSED.tradable()).isFalse();
		assertThat(MarketStatus.HOLIDAY.tradable()).isFalse();
	}
}
