package kr.ai.tomas.eventlog.adapter.in.aop;

import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicInteger;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** 이벤트 송신과 수신 경계에 방향, 순서, 데이터와 처리 결과를 DEBUG 로그로 기록합니다. */
@Slf4j
@Aspect
@Order(Ordered.LOWEST_PRECEDENCE - 10)
@RequiredArgsConstructor
public class EventCallLoggingAspect {
	private static final ThreadLocal<EventCallContext> EVENT_CONTEXT = new ThreadLocal<>();

	private final EventLogValueFormatter valueFormatter;

	/** 공통 이벤트 발행기를 통한 송신 요청을 기록합니다. */
	@Around("execution(public * kr.ai.tomas.common.event.ReliableEventPublisher.publish*(..))")
	public Object logSend(final ProceedingJoinPoint joinPoint) throws Throwable {
		if (!log.isDebugEnabled()) {
			return joinPoint.proceed();
		}
		return execute(joinPoint, EventDirection.SEND);
	}

	/** Spring 이벤트 리스너가 수신한 이벤트와 처리 결과를 기록합니다. */
	@Around("@annotation(org.springframework.context.event.EventListener)")
	public Object logReceive(final ProceedingJoinPoint joinPoint) throws Throwable {
		if (!log.isDebugEnabled()) {
			return joinPoint.proceed();
		}
		return execute(joinPoint, EventDirection.RECEIVE);
	}

	/** 이벤트 방향에 맞는 로그 컨텍스트를 구성하고 실제 함수를 실행합니다. */
	private Object execute(final ProceedingJoinPoint joinPoint, final EventDirection direction) throws Throwable {
		final EventCallContext context = context();
		final boolean rootCall = context.depth() == 0;
		final int sequence = context.nextSequence();
		final int depth = context.enter();
		final Object event = event(joinPoint);
		final EventCall invocation = new EventCall(
			context, sequence, depth, direction, methodName(joinPoint), System.nanoTime());
		logEntry(invocation, event);

		try {
			final Object result = joinPoint.proceed();
			if (result instanceof CompletionStage<?> completionStage) {
				return completionStage.whenComplete((value, throwable) ->
					logCompletion(invocation, new EventCallOutcome(value, throwable)));
			}
			logCompletion(invocation, new EventCallOutcome(result, null));
			logReturnedEvent(invocation, result);
			return result;
		} catch (final Throwable throwable) {
			logCompletion(invocation, new EventCallOutcome(null, throwable));
			throw throwable;
		} finally {
			context.exit();
			if (rootCall) {
				EVENT_CONTEXT.remove();
			}
		}
	}

	/** 이벤트 리스너 반환값이 후속 이벤트이면 Spring의 자동 재발행을 송신으로 기록합니다. */
	private void logReturnedEvent(final EventCall invocation, final Object result) {
		if (invocation.direction() != EventDirection.RECEIVE || result == null) {
			return;
		}
		final int sequence = invocation.context().nextSequence();
		log.debug("EVENT >>>>> REQ callId={}, sequence={}, depth={}, sender={}, event={}, payload={}, status=AUTO_PUBLISH",
			invocation.context().callId(), sequence(sequence), invocation.depth(), invocation.method(), eventName(result),
			valueFormatter.format(result));
	}

	/** 이벤트 진입 방향과 데이터를 기록합니다. */
	private void logEntry(final EventCall invocation, final Object event) {
		log.debug("EVENT {} callId={}, sequence={}, depth={}, {}={}, event={}, payload={}",
			invocation.direction().marker(), invocation.context().callId(), sequence(invocation.sequence()),
			invocation.depth(), invocation.direction().methodLabel(), invocation.method(), eventName(event),
			valueFormatter.format(event));
	}

	/** 이벤트 처리 완료 또는 실패 결과와 소요시간을 기록합니다. */
	private void logCompletion(final EventCall invocation, final EventCallOutcome outcome) {
		if (outcome.throwable() == null) {
			log.debug("EVENT {} callId={}, sequence={}, depth={}, {}={}, status=SUCCESS, result={}, elapsedMs={}",
				invocation.direction().marker(), invocation.context().callId(), sequence(invocation.sequence()),
				invocation.depth(), invocation.direction().methodLabel(), invocation.method(),
				valueFormatter.format(outcome.result()), elapsedMillis(invocation.startedAt()));
			return;
		}
		log.debug("EVENT {} callId={}, sequence={}, depth={}, {}={}, status=FAILURE, exception={}, elapsedMs={}",
			invocation.direction().marker(), invocation.context().callId(), sequence(invocation.sequence()),
			invocation.depth(), invocation.direction().methodLabel(), invocation.method(),
			valueFormatter.formatThrowable(outcome.throwable()), elapsedMillis(invocation.startedAt()));
	}

	private Object event(final ProceedingJoinPoint joinPoint) {
		final Object[] arguments = joinPoint.getArgs();
		return arguments == null || arguments.length == 0 ? null : arguments[0];
	}

	private String eventName(final Object event) {
		return event == null ? "N/A" : event.getClass().getSimpleName();
	}

	private String methodName(final ProceedingJoinPoint joinPoint) {
		final Class<?> targetClass = AopUtils.getTargetClass(joinPoint.getTarget());
		return targetClass.getSimpleName() + "." + joinPoint.getSignature().getName();
	}

	private EventCallContext context() {
		EventCallContext context = EVENT_CONTEXT.get();
		if (context == null) {
			context = new EventCallContext();
			EVENT_CONTEXT.set(context);
		}
		return context;
	}

	private String sequence(final int sequence) {
		return "%02d".formatted(sequence);
	}

	private double elapsedMillis(final long startedAt) {
		return (System.nanoTime() - startedAt) / 1_000_000.0;
	}

	/** 이벤트 송수신 한 번의 방향과 호출 정보를 묶습니다. */
	private record EventCall(
		EventCallContext context,
		int sequence,
		int depth,
		EventDirection direction,
		String method,
		long startedAt
	) {
	}

	/** 이벤트 처리의 반환값과 예외를 하나의 완료 결과로 묶습니다. */
	private record EventCallOutcome(Object result, Throwable throwable) {
	}

	private enum EventDirection {
		SEND(">>>>> REQ", "sender"),
		RECEIVE("<<<<< RES", "receiver");

		private final String marker;
		private final String methodLabel;

		EventDirection(final String marker, final String methodLabel) {
			this.marker = marker;
			this.methodLabel = methodLabel;
		}

		private String marker() {
			return marker;
		}

		private String methodLabel() {
			return methodLabel;
		}
	}

	/** 하나의 이벤트 발행 체인에서 송수신 순번과 중첩 깊이를 관리합니다. */
	private static final class EventCallContext {
		private static final AtomicInteger CALL_ID_SEQUENCE = new AtomicInteger();

		private final String callId = "EVT-%08d".formatted(CALL_ID_SEQUENCE.updateAndGet(value ->
			value == Integer.MAX_VALUE ? 1 : value + 1));
		private int sequence;
		private int depth;

		private String callId() {
			return callId;
		}

		private int nextSequence() {
			return ++sequence;
		}

		private int enter() {
			return depth++;
		}

		private void exit() {
			depth--;
		}

		private int depth() {
			return depth;
		}
	}
}
