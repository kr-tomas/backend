package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import java.util.Arrays;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.event.exception.EventException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Order(0)
@Component
@RequiredArgsConstructor
public class EventTraceAspect {
	private final EventIdGenerator eventIdGenerator;
	private final EventTraceContext eventTraceContext;

	/**
	 * 이벤트 추적 어노테이션에 따라 원본 ID를 생성하거나 전달받은 추적 ID를 전파합니다.
	 *
	 * @param joinPoint 대상 메서드 실행 지점
	 * @param eventTracked 이벤트 추적 설정
	 * @return 대상 메서드 실행 결과
	 * @throws Throwable 대상 메서드에서 발생한 예외
	 */
	@Around("@annotation(eventTracked)")
	public Object track(final ProceedingJoinPoint joinPoint, final EventTracked eventTracked) throws Throwable {
		final EventTrace trace = resolveTrace(joinPoint.getArgs(), eventTracked);
		eventTraceContext.push(trace);
		log.info("Event trace context started. method={}, orgEventId={}, trzEventId={}, propagation={}",
			joinPoint.getSignature().toShortString(), trace.orgEventId(), trace.trzEventId(),
			eventTracked.propagation());
		try {
			return joinPoint.proceed();
		} finally {
			eventTraceContext.pop();
		}
	}

	/** 어노테이션 전파 방식과 메서드 인자로 현재 추적 정보를 결정합니다. */
	private EventTrace resolveTrace(final Object[] arguments, final EventTracked eventTracked) {
		if (eventTracked.propagation() == EventTracePropagation.ORIGINAL) {
			return eventIdGenerator.generate(eventTracked.serviceCode());
		}
		if (eventTracked.propagation() == EventTracePropagation.REQUIRED) {
			return eventTraceContext.find()
				.orElseGet(() -> eventIdGenerator.generate(eventTracked.serviceCode()));
		}
		final EventTrace incomingTrace = Arrays.stream(arguments)
			.filter(TraceableEvent.class::isInstance)
			.map(TraceableEvent.class::cast)
			.map(TraceableEvent::trace)
			.findFirst()
			.orElseThrow(() -> new EventException(EVENT_TRACE_SOURCE_NOT_FOUND));
		return eventTracked.propagation() == EventTracePropagation.NEXT
			? incomingTrace.next()
			: incomingTrace;
	}
}
