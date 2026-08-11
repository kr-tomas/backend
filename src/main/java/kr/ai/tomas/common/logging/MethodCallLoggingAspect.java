package kr.ai.tomas.common.logging;

import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicInteger;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.Order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** 애플리케이션 경계의 함수 호출과 완료 결과를 DEBUG 로그로 기록합니다. */
@Slf4j
@Aspect
@Order()
@RequiredArgsConstructor
class MethodCallLoggingAspect {
	private static final String POINTCUT = "("
		+ "execution(public * kr.ai.tomas..application.service..*(..))"
		+ " || execution(public * kr.ai.tomas..adapter.in..*(..))"
		+ " || execution(public * kr.ai.tomas..adapter.out..*(..))"
		+ " || execution(public * kr.ai.tomas.common.event.ReliableEventPublisher.*(..))"
		+ ") && !within(kr.ai.tomas.eventlog..*)"
		+ " && !within(kr.ai.tomas..config..*)";
	private static final ThreadLocal<CallContext> CALL_CONTEXT = new ThreadLocal<>();

	private final LogValueFormatter valueFormatter;

	/** 동일 스레드의 중첩 호출에 순번과 깊이를 부여하고 실행 결과를 기록합니다. */
	@Around(POINTCUT)
	public Object logMethodCall(final ProceedingJoinPoint joinPoint) throws Throwable {
		if (!log.isDebugEnabled()) {
			return joinPoint.proceed();
		}

		final CallContext context = context();
		final boolean rootCall = context.depth() == 0;
		final int sequence = context.nextSequence();
		final int depth = context.enter();
		final CallInvocation invocation = new CallInvocation(
			context, sequence, depth, methodName(joinPoint), System.nanoTime());
		final String arguments = arguments(joinPoint);
		log.debug(">>>>> METHOD CALL  callId={}, sequence={}, depth={}, method={}, arguments={}",
			context.callId(), sequence(sequence), depth, invocation.method(), arguments);

		try {
			final Object result = joinPoint.proceed();
			if (result instanceof CompletionStage<?> completionStage) {
				return completionStage.whenComplete((value, throwable) -> {
					if (throwable == null) {
						logReturn(invocation, value);
					} else {
						logThrow(invocation, throwable);
					}
				});
			}
			logReturn(invocation, result);
			return result;
		} catch (final Throwable throwable) {
			logThrow(invocation, throwable);
			throw throwable;
		} finally {
			context.exit();
			if (rootCall) {
				CALL_CONTEXT.remove();
			}
		}
	}

	/** 함수의 실제 구현 클래스와 함수명을 로그 식별자로 변환합니다. */
	private String methodName(final ProceedingJoinPoint joinPoint) {
		final Class<?> targetClass = AopUtils.getTargetClass(joinPoint.getTarget());
		return targetClass.getSimpleName() + "." + joinPoint.getSignature().getName();
	}

	/** 함수 매개변수명과 값을 민감정보 마스킹 규칙에 따라 변환합니다. */
	private String arguments(final ProceedingJoinPoint joinPoint) {
		final MethodSignature signature = (MethodSignature)joinPoint.getSignature();
		return valueFormatter.formatArguments(signature.getParameterNames(), joinPoint.getArgs());
	}

	/** 정상 반환값과 소요시간을 기록합니다. */
	private void logReturn(final CallInvocation invocation, final Object result) {
		log.debug("<<<<< METHOD RETURN callId={}, sequence={}, depth={}, method={}, result={}, elapsedMs={}",
			invocation.context().callId(), sequence(invocation.sequence()), invocation.depth(), invocation.method(),
			valueFormatter.format(result), elapsedMillis(invocation.startedAt()));
	}

	/** 발생한 예외와 소요시간을 기록합니다. */
	private void logThrow(final CallInvocation invocation, final Throwable throwable) {
		log.debug("METHOD THROW  callId={}, sequence={}, depth={}, method={}, exception={}, elapsedMs={}",
			invocation.context().callId(), sequence(invocation.sequence()), invocation.depth(), invocation.method(),
			valueFormatter.formatThrowable(throwable), elapsedMillis(invocation.startedAt()));
	}

	private CallContext context() {
		CallContext context = CALL_CONTEXT.get();
		if (context == null) {
			context = new CallContext();
			CALL_CONTEXT.set(context);
		}
		return context;
	}

	private String sequence(final int sequence) {
		return "%02d".formatted(sequence);
	}

	private double elapsedMillis(final long startedAt) {
		return (System.nanoTime() - startedAt) / 1_000_000.0;
	}

	/** 한 번의 함수 호출 로그에 공통으로 사용되는 실행 정보를 묶습니다. */
	private record CallInvocation(CallContext context, int sequence, int depth, String method, long startedAt) {
	}

	/** 한 스레드에서 시작된 함수 호출 체인의 순번과 중첩 깊이를 관리합니다. */
	private static final class CallContext {
		private static final AtomicInteger CALL_ID_SEQUENCE = new AtomicInteger();

		private final String callId = "%08d".formatted(CALL_ID_SEQUENCE.updateAndGet(value ->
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
