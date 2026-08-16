package kr.ai.tomas.eventlog.adapter.in.aop;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.eventlog.domain.exception.EventLogException;

class EventInvocationTrackerTest {
	private final EventInvocationTracker tracker = new EventInvocationTracker();
	private final EventTrace trace = EventTrace.original(new EventId(
		"2026081003000000REPT" + "cccc-cccc-cccccccccccccc-ccccccccccc" + "00"));

	@Test
	void 호출_진입_순번과_부모_span을_생성한다() {
		final var parent = tracker.begin(trace);
		final var child = tracker.begin(trace);

		assertThat(parent.methodSequenceNumber()).isEqualTo("01");
		assertThat(parent.parentSpanId()).isNull();
		assertThat(child.methodSequenceNumber()).isEqualTo("02");
		assertThat(child.parentSpanId()).isEqualTo(parent.spanId());

		tracker.end();
		tracker.end();
	}

	@Test
	void 한_거래에서_호출_순번은_99를_초과할_수_없다() {
		for (int sequence = 1; sequence <= 99; sequence++) {
			tracker.begin(trace);
			tracker.end();
		}

		assertThatThrownBy(() -> tracker.begin(trace))
			.isInstanceOf(EventLogException.class)
			.hasFieldOrPropertyWithValue("code", "EVLG00002");
	}
}
