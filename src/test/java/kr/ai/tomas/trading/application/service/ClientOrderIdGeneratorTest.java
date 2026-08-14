package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;

class ClientOrderIdGeneratorTest {
	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-08-14T09:30:15.482Z"), ZoneOffset.UTC);

	@Test
	void 증권사코드_시각_밀리초_노드ID_시퀀스_난수로_36자_ID를_생성한다() {
		final ClientOrderIdGenerator generator = new ClientOrderIdGenerator(CLOCK, "20");

		final ClientOrderId clientOrderId = generator.generate(Broker.TOSS);

		assertThat(clientOrderId.value())
			.hasSize(36)
			.matches("TOSS20260814093015482[0-9A-Z]{2}[0-9A-Z]{4}[0-9A-Z]{9}");
		assertThat(clientOrderId.value().substring(21, 23)).isEqualTo("0K");
	}

	@Test
	void 연속으로_생성하면_서로_다른_ID를_반환한다() {
		final ClientOrderIdGenerator generator = new ClientOrderIdGenerator(CLOCK, "1");

		assertThat(generator.generate(Broker.TOSS)).isNotEqualTo(generator.generate(Broker.TOSS));
	}

	@Test
	void 증권사코드가_4자가_아니면_예외를_던진다() {
		final ClientOrderIdGenerator generator = new ClientOrderIdGenerator(CLOCK, "1");

		assertThatThrownBy(() -> generator.generate(new Broker("ABC")))
			.isInstanceOf(TradingException.class);
	}
}
