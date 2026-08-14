package kr.ai.tomas.trading.domain;

import static org.assertj.core.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;

class ClientOrderIdTest {
	@Test
	void 증권사코드와_생성시각과_난수로_멱등키를_생성한다() {
		/* given */
		final Clock clock = Clock.fixed(Instant.parse("2026-08-14T09:30:15Z"), ZoneOffset.UTC);

		/* when */
		final ClientOrderId clientOrderId = ClientOrderId.of(Broker.TOSS, clock);

		/* then */
		assertThat(clientOrderId.value())
			.hasSize(36)
			.startsWith("TOSS20260814093015");
	}

	@Test
	void 허용된_문자로만_구성되면_생성된다() {
		/* given */
		final String value = "order-2026-08-14_001";

		/* when */
		final ClientOrderId clientOrderId = new ClientOrderId(value);

		/* then */
		assertThat(clientOrderId.value()).isEqualTo(value);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" ", "order id", "order!id", "가나다"})
	void 공백_또는_허용되지_않은_문자가_있으면_예외를_던진다(final String value) {
		assertThatThrownBy(() -> new ClientOrderId(value))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.CLIENT_ORDER_ID_INVALID.getCode());
	}

	@Test
	void 최대_길이를_초과하면_예외를_던진다() {
		/* given */
		final String tooLong = "a".repeat(37);

		assertThatThrownBy(() -> new ClientOrderId(tooLong))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.CLIENT_ORDER_ID_INVALID.getCode());
	}
}
