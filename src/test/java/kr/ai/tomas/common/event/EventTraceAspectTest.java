package kr.ai.tomas.common.event;

import static org.assertj.core.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.exception.EventException;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class EventTraceAspectTest {
	/** ORIGINAL 어노테이션이 원본 ID를 만들고 실행 후 컨텍스트를 정리하는지 검증합니다. */
	@Test
	void ORIGINAL_어노테이션으로_원본_이벤트_ID를_생성한다() {
		/* given */
		final EventTraceContext context = new EventTraceContext();
		final TrackedTarget target = proxy(context);
		log.info("Testing ORIGINAL event trace aspect.");

		/* when */
		final EventTrace result = target.original();

		/* then */
		assertThat(result.orgEventIdValue()).contains("REPT").endsWith("00");
		assertThat(result.trzEventIdValue()).contains("REPT").endsWith("01");
		assertContextEmpty(context);
	}

	/** NEXT와 CURRENT 어노테이션이 이벤트 인자의 추적 정보를 올바르게 전파하는지 검증합니다. */
	@Test
	void 이벤트_인자에서_NEXT와_CURRENT_추적_ID를_전파한다() {
		/* given */
		final EventTraceContext context = new EventTraceContext();
		final TrackedTarget target = proxy(context);
		final TestEvent original = new TestEvent(originalTrace());

		/* when */
		final EventTrace next = target.next(original);
		final EventTrace current = target.current(new TestEvent(next));

		/* then */
		assertThat(next.orgEventId()).isEqualTo(original.traceOrgEventId());
		assertThat(original.traceOrgEventIdValue()).isEqualTo(next.orgEventIdValue());
		assertThat(next.trzEventIdValue()).endsWith("02");
		assertThat(original.traceTrzEventId()).isNotNull();
		assertThat(original.traceTrzEventIdValue()).endsWith("01");
		assertThat(original.traceTrzEventSequence()).isEqualTo(1);
		assertThat(current).isEqualTo(next);
		assertContextEmpty(context);
	}

	/** REQUIRED가 기존 컨텍스트를 유지하고 없을 때 모듈 서비스 코드로 생성하는지 검증합니다. */
	@Test
	void REQUIRED는_기존_추적정보를_유지하거나_새로_생성한다() {
		/* given */
		final EventTraceContext context = new EventTraceContext();
		final TrackedTarget target = proxy(context);

		/* when */
		final EventTrace created = target.required();
		context.push(originalTrace());
		final EventTrace inherited = target.required();
		context.pop();

		/* then */
		assertThat(created.orgEventIdValue()).contains("ANLY").endsWith("00");
		assertThat(inherited).isEqualTo(originalTrace());
		assertContextEmpty(context);
	}

	/** 이벤트 인자가 없거나 대상 메서드가 실패해도 예외와 컨텍스트 정리를 보장하는지 검증합니다. */
	@Test
	void 추적할_이벤트가_없으면_오류를_반환하고_실패한_메서드의_컨텍스트를_정리한다() {
		/* given */
		final EventTraceContext context = new EventTraceContext();
		final TrackedTarget target = proxy(context);

		/* when & then */
		assertThatThrownBy(target::missingSource)
			.isInstanceOf(EventException.class)
			.hasFieldOrPropertyWithValue("code", "EVNT00009");
		assertThatThrownBy(target::fail)
			.isInstanceOf(IllegalStateException.class)
			.hasMessage("target failure");
		assertContextEmpty(context);
	}

	/** 중첩 이벤트가 종료되면 바깥 이벤트 추적 컨텍스트를 복원하는지 검증합니다. */
	@Test
	void 중첩_이벤트_종료_후_이전_추적_컨텍스트를_복원한다() {
		/* given */
		final EventTraceContext context = new EventTraceContext();
		final EventTrace original = originalTrace();
		final EventTrace nested = original.next();

		/* when */
		context.push(original);
		context.push(nested);

		/* then */
		assertThat(context.current()).isEqualTo(nested);
		context.pop();
		assertThat(context.current()).isEqualTo(original);
		context.pop();
		assertContextEmpty(context);
	}

	/** AspectJ 프록시가 적용된 테스트 대상을 생성합니다. */
	private static TrackedTarget proxy(final EventTraceContext context) {
		final TrackedTarget target = new TrackedTarget(context);
		final AspectJProxyFactory factory = new AspectJProxyFactory(target);
		final Clock clock = Clock.fixed(Instant.parse("2026-08-10T03:00:00.120Z"), ZoneOffset.UTC);
		factory.addAspect(new EventTraceAspect(new EventIdGenerator(clock, new ObjectIdGenerator(clock)), context));
		return factory.getProxy();
	}

	/** 현재 추적 컨텍스트가 비어 있는지 검증합니다. */
	private static void assertContextEmpty(final EventTraceContext context) {
		assertThatThrownBy(context::current)
			.isInstanceOf(EventException.class)
			.hasFieldOrPropertyWithValue("code", "EVNT00008");
	}

	/** 테스트용 원본 이벤트 추적 정보를 생성합니다. */
	private static EventTrace originalTrace() {
		return EventTrace.original(new EventId(
			"2026081003000012REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
	}

	private record TestEvent(EventTrace trace) implements TraceableEvent {
	}

	@RequiredArgsConstructor
	private static class TrackedTarget {
		private final EventTraceContext context;

		/** 원본 추적 정보를 반환합니다. */
		@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
		public EventTrace original() {
			return context.current();
		}

		/** 다음 추적 정보를 반환합니다. */
		@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.NEXT)
		public EventTrace next(final TestEvent event) {
			return context.current();
		}

		/** 현재 추적 정보를 반환합니다. */
		@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.CURRENT)
		public EventTrace current(final TestEvent event) {
			return context.current();
		}

		/** 추적할 이벤트 인자가 없는 메서드입니다. */
		@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.NEXT)
		public EventTrace missingSource() {
			return context.current();
		}

		/** 대상 메서드 예외 상황을 생성합니다. */
		@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
		public EventTrace fail() {
			throw new IllegalStateException("target failure");
		}

		/** 기존 컨텍스트를 사용하거나 Analysis 원본 추적 정보를 생성합니다. */
		@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.REQUIRED)
		public EventTrace required() {
			return context.current();
		}
	}
}
