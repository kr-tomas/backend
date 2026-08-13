package kr.ai.tomas.trading.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarketTest {

	/**
	 * 소문자와 공백이 섞인 시장 코드를 정규화해 찾는지 검증합니다.
	 */
	@Test
	void 시장_코드를_정규화하면_해당_시장을_반환한다() {
		/* given */
		final String code = " us ";
		log.info("시장 코드 정규화를 테스트합니다. code={}", code);

		/* when */
		final Market market = Market.from(code);

		/* then */
		assertThat(market).isEqualTo(Market.US);
		assertThat(market.code()).isEqualTo("US");
		assertThat(market.country()).isEqualTo("US");
		assertThat(market.zoneId().getId()).isEqualTo("America/New_York");
	}

	/**
	 * 국내 시장의 현지 시간대를 확인합니다.
	 */
	@Test
	void 국내_시장을_조회하면_국내_시간대를_반환한다() {
		/* given */
		log.info("국내 시장 시간대를 테스트합니다.");

		/* when */
		final Market market = Market.from("KR");

		/* then */
		assertThat(market).isEqualTo(Market.KR);
		assertThat(market.zoneId().getId()).isEqualTo("Asia/Seoul");
	}

	/**
	 * 지원하지 않는 시장 코드를 거부하는지 검증합니다.
	 *
	 * @param code 지원하지 않는 시장 코드
	 */
	@ParameterizedTest
	@ValueSource(strings = {"JP", "kospi", "  "})
	void 지원하지_않는_시장_코드를_전달하면_예외가_발생한다(final String code) {
		/* given */
		log.info("지원하지 않는 시장 코드를 테스트합니다. code={}", code);

		/* when */
		/* then */
		assertThatThrownBy(() -> Market.from(code))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.UNSUPPORTED_MARKET.getCode());
	}

	/**
	 * 비어 있는 시장 코드를 거부하는지 검증합니다.
	 *
	 * @param code 비어 있는 시장 코드
	 */
	@ParameterizedTest
	@NullAndEmptySource
	void 시장_코드가_없으면_예외가_발생한다(final String code) {
		/* given */
		log.info("빈 시장 코드를 테스트합니다. code={}", code);

		/* when */
		/* then */
		assertThatThrownBy(() -> Market.from(code))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.UNSUPPORTED_MARKET.getCode());
	}
}
