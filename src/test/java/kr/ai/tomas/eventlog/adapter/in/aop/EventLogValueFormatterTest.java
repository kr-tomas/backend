package kr.ai.tomas.eventlog.adapter.in.aop;

import static org.assertj.core.api.Assertions.*;

import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

class EventLogValueFormatterTest {
	private final EventLogValueFormatter formatter = new EventLogValueFormatter();

	@Test
	void 이벤트_record와_map의_민감정보를_마스킹한다() {
		final TestEvent event = new TestEvent("request", "123-456-789", Map.of("access_token", "secret"));

		assertThat(formatter.format(event))
			.contains("name=\"request\"")
			.contains("accountNumber=[MASKED]")
			.contains("access_token=[MASKED]")
			.doesNotContain("123-456-789", "secret");
	}

	@Test
	void 이벤트_목록은_최대_개수까지만_표시한다() {
		final var values = IntStream.rangeClosed(1, 11).boxed().toList();

		assertThat(formatter.format(values)).contains("...(1 more)").doesNotContain("11]");
	}

	@Test
	void 비동기_래퍼의_원인_예외를_표시한다() {
		final Throwable throwable = new CompletionException(new IllegalStateException("failed"));

		assertThat(formatter.formatThrowable(throwable))
			.isEqualTo("IllegalStateException(message=failed)");
	}

	private record TestEvent(String name, String accountNumber, Map<String, String> metadata) {
	}
}
