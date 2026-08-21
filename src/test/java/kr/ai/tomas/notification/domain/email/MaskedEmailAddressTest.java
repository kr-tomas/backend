package kr.ai.tomas.notification.domain.email;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class MaskedEmailAddressTest {
	private static final Logger log = LoggerFactory.getLogger(MaskedEmailAddressTest.class);

	@Test
	void 로컬_파트는_앞_네_글자만_남기고_도메인을_분리한다() {
		final MaskedEmailAddress masked = MaskedEmailAddress.from(
			new EmailAddress("customer@EXAMPLE.COM"));

		log.info("Masked email localPart={}, domain={}", masked.localPart(), masked.domain());
		assertThat(masked.localPart()).isEqualTo("cust****");
		assertThat(masked.domain()).isEqualTo("example.com");
	}

	@Test
	void 네_글자_이하의_로컬_파트는_그대로_저장한다() {
		final MaskedEmailAddress masked = MaskedEmailAddress.from(new EmailAddress("kim@example.com"));

		log.info("Short email localPart={}, domain={}", masked.localPart(), masked.domain());
		assertThat(masked.localPart()).isEqualTo("kim");
	}
}
