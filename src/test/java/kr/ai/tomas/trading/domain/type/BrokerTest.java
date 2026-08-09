package kr.ai.tomas.trading.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class BrokerTest {
	/**
	 * 브로커 코드를 정규화하여 지원하는 브로커로 변환하는지 검증합니다.
	 */
	@Test
	@DisplayName("브로커 코드를 정규화하여 변환한다")
	void 브로커_코드를_정규화하여_변환한다() {
		/* given */
		String code = " toss ";
		log.info("브로커 코드 변환을 테스트합니다. input={}", code);

		/* when */
		Broker actual = Broker.from(code);

		/* then */
		assertThat(actual).isEqualTo(Broker.TOSS);
		log.info("브로커 코드 변환 결과입니다. broker={}", actual);
	}

	/**
	 * 지원하지 않는 브로커 코드가 전달되면 거래 도메인 예외가 발생하는지 검증합니다.
	 */
	@Test
	@DisplayName("지원하지 않는 브로커 코드는 예외가 발생한다")
	void 지원하지_않는_브로커_코드는_예외가_발생한다() {
		/* given */
		String code = "UNKNOWN";
		log.info("미지원 브로커 코드 예외를 테스트합니다. input={}", code);

		/* when & then */
		assertThatThrownBy(() -> Broker.from(code))
			.isInstanceOf(TradingException.class)
			.hasFieldOrPropertyWithValue("code", "BROK00001")
			.hasFieldOrPropertyWithValue("message", "지원하지 않는 증권사 코드입니다.");
		log.info("미지원 브로커 코드가 거래 도메인 예외로 변환되었습니다. errorCode={}", "BROK00001");
	}

	/**
	 * 비어 있는 브로커 코드가 전달되면 거래 도메인 예외가 발생하는지 검증합니다.
	 */
	@Test
	@DisplayName("비어 있는 브로커 코드는 예외가 발생한다")
	void 비어_있는_브로커_코드는_예외가_발생한다() {
		/* given */
		String code = " ";
		log.info("빈 브로커 코드 예외를 테스트합니다.");

		/* when & then */
		assertThatThrownBy(() -> Broker.from(code))
			.isInstanceOf(TradingException.class)
			.hasFieldOrPropertyWithValue("code", "BROK00001");
		log.info("빈 브로커 코드가 거래 도메인 예외로 변환되었습니다. errorCode={}", "BROK00001");
	}
}
