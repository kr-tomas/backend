package kr.ai.tomas.eventlog.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.eventlog.application.command.RecordEventExecutionCommand;
import kr.ai.tomas.eventlog.application.port.in.RecordEventExecutionUseCase;
import kr.ai.tomas.eventlog.application.port.out.EventExecutionLogPort;
import kr.ai.tomas.eventlog.config.EventLogAsyncConfig;

@SpringJUnitConfig(classes = {EventLogAsyncConfig.class, RecordEventExecutionAsyncTest.TestConfig.class})
class RecordEventExecutionAsyncTest {
	@Autowired
	RecordEventExecutionUseCase useCase;

	@Autowired
	AsyncProbe asyncProbe;

	@Test
	void 이벤트_로그를_호출_스레드와_다른_스레드에서_저장한다() throws InterruptedException {
		final String callerThread = Thread.currentThread().getName();

		useCase.recordSuccess(command());

		assertThat(asyncProbe.completed.await(2, TimeUnit.SECONDS)).isTrue();
		assertThat(asyncProbe.workerThread.get())
			.startsWith("event-log-")
			.isNotEqualTo(callerThread);
	}

	private static RecordEventExecutionCommand command() {
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		return RecordEventExecutionCommand.builder()
			.trace(EventTrace.original(new EventId(
				"2026081003000000EVLG" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00")))
			.serviceCode(EventServiceCode.EVENT_LOG)
			.eventName("record")
			.methodSignature("EventLog.record()")
			.methodSequenceNumber("01")
			.spanId(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"))
			.retryAttempt(0)
			.startedAt(now)
			.completedAt(now)
			.elapsedMilliseconds(0L)
			.build();
	}

	@Configuration
	static class TestConfig {
		@Bean
		AsyncProbe asyncProbe() {
			return new AsyncProbe();
		}

		@Bean
		EventExecutionLogPort eventExecutionLogPort(final AsyncProbe probe) {
			final EventExecutionLogPort port = mock(EventExecutionLogPort.class);
			doAnswer(invocation -> {
				probe.workerThread.set(Thread.currentThread().getName());
				probe.completed.countDown();
				return null;
			}).when(port).save(any());
			return port;
		}

		@Bean
		RecordEventExecutionUseCase recordEventExecutionUseCase(final EventExecutionLogPort port) {
			return new RecordEventExecutionService(port);
		}
	}

	static class AsyncProbe {
		private final CountDownLatch completed = new CountDownLatch(1);
		private final AtomicReference<String> workerThread = new AtomicReference<>();
	}
}
