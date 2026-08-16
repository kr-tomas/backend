package kr.ai.tomas.common.event;

import static org.assertj.core.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import kr.ai.tomas.common.event.exception.EventException;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class EventIdGeneratorTest {
	/** 요청 형식의 최초 이벤트 ID를 생성하고 UUID 랜덤값으로 중복을 방지하는지 검증합니다. */
	@Test
	void 원거래는_00_트랜잭션은_01로_최초_이벤트_ID를_생성한다() {
		/* given */
		final Clock clock = Clock.fixed(Instant.parse("2026-08-10T03:00:00.120Z"), ZoneOffset.UTC);
		final EventIdGenerator generator = new EventIdGenerator(clock, new ObjectIdGenerator(clock));
		log.info("Testing original event ID generation. serviceCode={}", "rept");

		/* when */
		final EventTrace first = generator.generate(EventServiceCode.REPORTING);
		final EventTrace second = generator.generate(EventServiceCode.REPORTING);

		/* then */
		assertThat(first.orgEventIdValue())
			.matches("2026081003000012REPTREPT-TRAC-[0-9A-Za-z]{14}-[0-9A-Za-z]{11}00");
		assertThat(first.trzEventIdValue())
			.matches("2026081003000012REPTREPT-TRAC-[0-9A-Za-z]{14}-[0-9A-Za-z]{11}01");
		assertThat(first.trzEventId().sequence()).isEqualTo(1);
		assertThat(first.orgEventId().sequence()).isZero();
		assertThat(first.orgEventId().isOriginal()).isTrue();
		assertThat(second.orgEventId()).isNotEqualTo(first.orgEventId());
		log.info("Original event ID verified. orgEventId={}, trzEventId={}", first.orgEventId(), first.trzEventId());
	}

	/** 후속 이벤트마다 원본 ID는 유지하고 trzId를 1씩 증가시키는지 검증합니다. */
	@Test
	void 후속_이벤트의_trzId를_1씩_증가시킨다() {
		/* given */
		final EventTrace original = EventTrace.original(eventId("00"));

		/* when */
		final EventTrace firstTrace = original.next();
		final EventTrace secondTrace = firstTrace.next();

		/* then */
		assertThat(firstTrace.orgEventId()).isEqualTo(original.orgEventId());
		assertThat(original.trzEventIdValue()).endsWith("01");
		assertThat(firstTrace.trzEventIdValue()).endsWith("02");
		assertThat(secondTrace.trzEventIdValue()).endsWith("03");
		assertThat(secondTrace.trzEventSequence()).isEqualTo(3);
		assertThat(secondTrace.trzEventId().sequence()).isEqualTo(3);
	}

	/** 잘못된 이벤트 ID와 서비스 코드를 거부하는지 검증합니다. */
	@Test
	void 이벤트_ID와_서비스코드_형식을_검증한다() {
		/* given */
		final EventIdGenerator generator = new EventIdGenerator(Clock.systemUTC(), new ObjectIdGenerator(Clock.systemUTC()));

		/* when & then */
		assertEventError(() -> new EventId(null), "EVNT00001");
		assertEventError(() -> new EventId("invalid"), "EVNT00001");
		assertEventError(() -> generator.generate(null), "EVNT00003");
		assertEventError(() -> EventServiceCode.from(null), "EVNT00003");
		assertEventError(() -> EventServiceCode.from(" "), "EVNT00003");
		assertEventError(() -> EventServiceCode.from("REPORT"), "EVNT00004");
		assertThat(EventServiceCode.from(" rept ")).isEqualTo(EventServiceCode.REPORTING);
		assertThat(EventServiceCode.TRADING.getCode()).isEqualTo("TRAD");
		assertThat(EventServiceCode.ANALYSIS.getCode()).isEqualTo("ANLY");
		assertThat(EventServiceCode.EXCHANGE.getCode()).isEqualTo("EXCH");
		assertThat(EventServiceCode.EVENT_LOG.getCode()).isEqualTo("EVLG");
		assertThat(EventServiceCode.from(" evlg ")).isEqualTo(EventServiceCode.EVENT_LOG);
		assertEventError(() -> EventTrace.original(eventId("01")), "EVNT00006");
		assertEventError(() -> new EventTrace(eventId("00"), eventId("00")), "EVNT00010");
		assertEventError(() -> new EventTrace(null, eventId("00")), "EVNT00005");
		assertEventError(() -> new EventTrace(eventId("00"), null), "EVNT00005");
		assertThatThrownBy(() -> new EventTrace(eventId("01"), eventId("01")))
			.isInstanceOf(EventException.class)
			.hasFieldOrPropertyWithValue("code", "EVNT00006");
		assertThatThrownBy(() -> new EventTrace(eventId("00"), new EventId(
			"2026081003000012REPT" + "bbbb-bbbb-bbbbbbbbbbbbbb-bbbbbbbbbbb" + "01")))
			.isInstanceOf(EventException.class)
			.hasFieldOrPropertyWithValue("code", "EVNT00007");
		assertThat(eventId("01").isOriginal()).isFalse();
	}

	/** 추적 순번이 99를 초과하지 못하도록 검증합니다. */
	@Test
	void trzId_순번은_99를_초과할_수_없다() {
		/* given */
		final EventId last = eventId("99");

		/* when & then */
		assertEventError(last::next, "EVNT00002");
	}

	/** 이벤트 예외와 오류 코드를 검증합니다. */
	private static void assertEventError(final ThrowingCallable callable, final String code) {
		assertThatThrownBy(callable)
			.isInstanceOf(EventException.class)
			.hasFieldOrPropertyWithValue("code", code);
	}

	/** 테스트용 이벤트 ID를 생성합니다. */
	private static EventId eventId(final String sequence) {
		return new EventId("2026081003000012REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + sequence);
	}
}
