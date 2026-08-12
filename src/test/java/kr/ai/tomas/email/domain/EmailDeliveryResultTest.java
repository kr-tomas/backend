package kr.ai.tomas.email.domain;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.email.domain.exception.EmailException;

class EmailDeliveryResultTest {
	@Test
	void 발송_결과의_식별자와_완료시각은_필수다() {
		assertThat(new EmailDeliveryResult(UUID.randomUUID(), Instant.parse("2026-08-12T00:00:00Z")))
			.isNotNull();
		assertThatThrownBy(() -> new EmailDeliveryResult(null, Instant.now()))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "EMAL00010");
		assertThatThrownBy(() -> new EmailDeliveryResult(UUID.randomUUID(), null))
			.isInstanceOf(EmailException.class);
	}
}
