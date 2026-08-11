package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Objects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.exception.EventException;
import lombok.RequiredArgsConstructor;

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
	 * @return 대상 메서드 실행 결과
	 * @throws Throwable 대상 메서드에서 발생한 예외
	 */
	@Around("@annotation(kr.ai.tomas.common.event.annotation.EventTracked)")
	public Object track(final ProceedingJoinPoint joinPoint) throws Throwable {
		return track(joinPoint, eventTracked(joinPoint));
	}

	/** 조회한 이벤트 추적 설정으로 컨텍스트를 구성하고 대상 메서드를 실행합니다. */
	Object track(final ProceedingJoinPoint joinPoint, final EventTracked eventTracked) throws Throwable {
		final EventTrace trace = resolveTrace(joinPoint.getArgs(), eventTracked);
		eventTraceContext.push(trace);
		try {
			return joinPoint.proceed();
		} finally {
			eventTraceContext.pop();
		}
	}

	/** 비동기 스레드에서도 동작하도록 대상 메서드에서 추적 어노테이션을 직접 조회합니다. */
	private EventTracked eventTracked(final ProceedingJoinPoint joinPoint) {
		final MethodSignature signature = (MethodSignature)joinPoint.getSignature();
		final Class<?> targetClass = joinPoint.getTarget().getClass();
		final Method method = AopUtils.getMostSpecificMethod(signature.getMethod(), targetClass);
		return Objects.requireNonNull(AnnotatedElementUtils.findMergedAnnotation(method, EventTracked.class),
			"EventTracked annotation is required");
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
