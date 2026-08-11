package kr.ai.tomas.eventlog.adapter.in.aop;

import static kr.ai.tomas.eventlog.domain.exception.EventLogErrorCode.*;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.eventlog.domain.exception.EventLogException;

/** 거래별 호출 진입 순번과 중첩 호출 관계를 생성합니다. */
@Component
public class EventInvocationTracker {
	private static final int MAX_METHOD_SEQUENCE = 99;
	private final Cache<String, AtomicInteger> sequences = Caffeine.newBuilder()
		.maximumSize(100_000)
		.expireAfterAccess(Duration.ofMinutes(10))
		.build();
	private final ThreadLocal<Deque<UUID>> spans = ThreadLocal.withInitial(ArrayDeque::new);

	public EventInvocationMetadata begin(final EventTrace trace) {
		final int sequence = sequences.get(trace.trzEventIdValue(), ignored -> new AtomicInteger()).incrementAndGet();
		if (sequence > MAX_METHOD_SEQUENCE) {
			throw new EventLogException(METHOD_SEQUENCE_EXCEEDED);
		}
		final Deque<UUID> currentSpans = spans.get();
		final UUID spanId = UUID.randomUUID();
		final UUID parentSpanId = currentSpans.peek();
		currentSpans.push(spanId);
		return new EventInvocationMetadata("%02d".formatted(sequence), spanId, parentSpanId);
	}

	public void end() {
		final Deque<UUID> currentSpans = spans.get();
		currentSpans.pop();
		if (currentSpans.isEmpty()) {
			spans.remove();
		}
	}

	public record EventInvocationMetadata(String methodSequenceNumber, UUID spanId, UUID parentSpanId) {
	}
}
