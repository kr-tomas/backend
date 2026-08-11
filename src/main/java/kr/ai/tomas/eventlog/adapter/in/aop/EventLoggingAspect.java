package kr.ai.tomas.eventlog.adapter.in.aop;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.CompletionStage;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.event.TraceableEvent;
import kr.ai.tomas.common.retry.RetryAttemptContext;
import kr.ai.tomas.eventlog.adapter.in.aop.EventInvocationTracker.EventInvocationMetadata;
import kr.ai.tomas.eventlog.application.command.RecordEventExecutionCommand;
import kr.ai.tomas.eventlog.application.command.PrepareEventTransactionCommand;
import kr.ai.tomas.eventlog.application.port.in.RecordEventExecutionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Order(1)
@Component
@RequiredArgsConstructor
public class EventLoggingAspect {
	private final RecordEventExecutionUseCase recordEventExecutionUseCase;
	private final EventTraceContext eventTraceContext;
	private final EventInvocationTracker invocationTracker;
	private final Clock clock;

	/** 추적 대상 이벤트의 성공 또는 실패 실행 이력을 저장합니다. */
	@Around("@annotation(kr.ai.tomas.common.event.annotation.EventTracked)")
	public Object log(final ProceedingJoinPoint joinPoint) throws Throwable {
		return log(joinPoint, eventTracked(joinPoint));
	}

	/** 조회한 이벤트 추적 설정으로 대상 실행의 성공 또는 실패 이력을 저장합니다. */
	Object log(final ProceedingJoinPoint joinPoint, final EventTracked eventTracked) throws Throwable {
		final EventTrace trace = eventTraceContext.current();
		final EventInvocationMetadata metadata;
		try {
			metadata = invocationTracker.begin(trace);
		} catch (final RuntimeException loggingException) {
			log.error("Event invocation tracking failed. orgEventId={}, trzEventId={}, method={}",
				trace.orgEventId(), trace.trzEventId(), joinPoint.getSignature().toShortString(), loggingException);
			return joinPoint.proceed();
		}
		final EventInvocation invocation = new EventInvocation(
			joinPoint, eventTracked, trace, metadata, eventName(joinPoint), RetryAttemptContext.current(),
			Instant.now(clock));
		logTraceContextStarted(invocation);
		if (trace.trzEventSequence() == 1) {
			prepareOriginalSafely(trace);
		}
		prepareTransactionSafely(invocation);
		try {
			final Object result = joinPoint.proceed();
			if (result instanceof CompletionStage<?> completionStage) {
				return completionStage.whenComplete((value, throwable) ->
					recordSafely(command(invocation), throwable));
			}
			recordSafely(command(invocation), null);
			return result;
		} catch (final Throwable throwable) {
			recordSafely(command(invocation), throwable);
			throw throwable;
		} finally {
			invocationTracker.end();
		}
	}

	/** 메서드 완료 순서와 무관하게 거래 이벤트 대표 정보를 진입 시점에 준비합니다. */
	private void prepareTransactionSafely(final EventInvocation invocation) {
		try {
			recordEventExecutionUseCase.prepareTransaction(PrepareEventTransactionCommand.builder()
				.trace(invocation.trace())
				.serviceCode(invocation.eventTracked().serviceCode())
				.eventName(invocation.eventName())
				.startedAt(invocation.startedAt())
				.build());
		} catch (final RuntimeException loggingException) {
			log.error("Transaction event log preparation failed. orgEventId={}, trzEventId={}",
				invocation.trace().orgEventId(), invocation.trace().trzEventId(), loggingException);
		}
	}

	/** 이벤트 인자가 있으면 실제 이벤트 타입을, 없으면 진입 메서드명을 반환합니다. */
	private String eventName(final ProceedingJoinPoint joinPoint) {
		final Object[] arguments = joinPoint.getArgs();
		return Arrays.stream(arguments == null ? new Object[0] : arguments)
			.filter(TraceableEvent.class::isInstance)
			.map(Object::getClass)
			.map(Class::getSimpleName)
			.findFirst()
			.orElseGet(() -> joinPoint.getSignature().getName());
	}

	/** Common Event가 구성한 현재 추적 컨텍스트를 이벤트 로깅 경계에서 기록합니다. */
	private void logTraceContextStarted(final EventInvocation invocation) {
		log.debug("Event trace context started. method={}, orgEventId={}, trzEventId={}, propagation={}",
			invocation.joinPoint().getSignature().toShortString(), invocation.trace().orgEventId(),
			invocation.trace().trzEventId(), invocation.eventTracked().propagation());
	}

	/** 비동기 재시도에서도 동작하도록 대상 메서드에서 추적 어노테이션을 직접 조회합니다. */
	private EventTracked eventTracked(final ProceedingJoinPoint joinPoint) {
		final MethodSignature signature = (MethodSignature)joinPoint.getSignature();
		final Class<?> targetClass = joinPoint.getTarget().getClass();
		final Method method = AopUtils.getMostSpecificMethod(signature.getMethod(), targetClass);
		return Objects.requireNonNull(AnnotatedElementUtils.findMergedAnnotation(method, EventTracked.class),
			"EventTracked annotation is required");
	}

	/** 비동기 원거래 준비 요청 실패가 비즈니스 실행을 방해하지 않도록 격리합니다. */
	private void prepareOriginalSafely(final EventTrace trace) {
		try {
			recordEventExecutionUseCase.prepareOriginal(trace);
		} catch (final RuntimeException loggingException) {
			log.error("Original event log preparation failed. orgEventId={}, trzEventId={}",
				trace.orgEventId(), trace.trzEventId(), loggingException);
		}
	}

	/** 현재 실행 정보를 저장 명령으로 변환합니다. */
	private RecordEventExecutionCommand command(final EventInvocation invocation) {
		final Instant completedAt = Instant.now(clock);
		return RecordEventExecutionCommand.builder()
			.trace(invocation.trace())
			.serviceCode(invocation.eventTracked().serviceCode())
			.eventName(invocation.eventName())
			.methodSignature(invocation.joinPoint().getSignature().toLongString())
			.methodSequenceNumber(invocation.metadata().methodSequenceNumber())
			.spanId(invocation.metadata().spanId())
			.parentSpanId(invocation.metadata().parentSpanId())
			.retryAttempt(invocation.retryAttempt())
			.startedAt(invocation.startedAt())
			.completedAt(completedAt)
			.elapsedMilliseconds(Duration.between(invocation.startedAt(), completedAt).toMillis())
			.build();
	}

	/** 로그 저장 실패가 원래 비즈니스 실행 결과를 변경하지 않도록 격리합니다. */
	private void recordSafely(final RecordEventExecutionCommand command, final Throwable throwable) {
		try {
			if (throwable == null) {
				recordEventExecutionUseCase.recordSuccess(command);
			} else {
				recordEventExecutionUseCase.recordFailure(command, throwable);
			}
		} catch (final RuntimeException loggingException) {
			log.error("Event execution log storage failed. orgEventId={}, trzEventId={}, method={}",
				command.traceOrgEventId(), command.traceTrzEventId(), command.methodSignature(), loggingException);
		}
	}

	/** 이벤트 추적 대상 한 번의 실행에 필요한 AOP 상태를 묶습니다. */
	private record EventInvocation(
		ProceedingJoinPoint joinPoint,
		EventTracked eventTracked,
		EventTrace trace,
		EventInvocationMetadata metadata,
		String eventName,
		int retryAttempt,
		Instant startedAt
	) {
	}
}
