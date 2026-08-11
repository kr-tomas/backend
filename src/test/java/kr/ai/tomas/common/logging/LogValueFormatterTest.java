package kr.ai.tomas.common.logging;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class LogValueFormatterTest {
	private final LogValueFormatter formatter = new LogValueFormatter();

	@Test
	void 매개변수와_record의_민감정보를_마스킹한다() {
		final Credentials credentials = new Credentials("user", "secret-value", "123-456");

		assertThat(formatter.formatArguments(
			new String[] {"request", "accessToken"},
			new Object[] {credentials, "token-value"}
		)).isEqualTo("[request=Credentials(userId=\"user\", clientSecret=[MASKED], accountNumber=[MASKED]), "
			+ "accessToken=[MASKED]]");
	}

	@Test
	void 컬렉션과_map을_안전한_문자열로_변환한다() {
		assertThat(formatter.format(List.of(1, 2, 3))).isEqualTo("[1, 2, 3]");
		assertThat(formatter.format(Map.of("token", "secret", "status", "ok")))
			.contains("token=[MASKED]", "status=\"ok\"");
	}

	@Test
	void 일반_객체의_toString은_호출하지_않는다() {
		assertThat(formatter.format(new UnsafeValue())).isEqualTo("<UnsafeValue>");
	}

	record Credentials(String userId, String clientSecret, String accountNumber) {
	}

	private static final class UnsafeValue {
		@Override
		public String toString() {
			throw new AssertionError("toString must not be called");
		}
	}
}
