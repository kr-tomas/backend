package kr.ai.tomas.common.retry;

import static kr.ai.tomas.common.retry.exception.RetryErrorCode.*;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;

import kr.ai.tomas.common.exception.GlobalException;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.retry.exception.RetryException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Order(-1)
@Component
public class RetryAspect {
	private final RetrySleeper retrySleeper;
	private final RetryContextPropagator retryContextPropagator;
	private final Executor retryExecutor;

	public RetryAspect(
		final RetrySleeper retrySleeper,
		final RetryContextPropagator retryContextPropagator,
		@Qualifier("retryExecutor") final Executor retryExecutor
	) {
		this.retrySleeper = retrySleeper;
		this.retryContextPropagator = retryContextPropagator;
		this.retryExecutor = retryExecutor;
	}

	/** 재시도 가능한 HTTP 상태 코드 응답에 한해 설정된 지수 백오프로 외부 API를 재호출합니다. */
	@Around("@annotation(retry)")
	public Object retry(final ProceedingJoinPoint joinPoint, final RetryableOperation retry) throws Throwable {
		validate(retry);
		if (retry.mode() == RetryExecutionMode.ASYNC) {
			return retryAsync(joinPoint, retry);
		}
		return retrySync(joinPoint, retry);
	}

	/** 호출 스레드에서 외부 API 결과가 결정될 때까지 동기 재시도를 수행합니다. */
	private Object retrySync(final ProceedingJoinPoint joinPoint, final RetryableOperation retry) throws Throwable {
		int retryNumber = 0;
		while (true) {
			try {
				return proceedWithAttempt(joinPoint, retryNumber);
			} catch (final Throwable throwable) {
				if (isRetryExhausted(retryNumber, retry) || !isRetryable(throwable, retry)) {
					logFinalFailure(new RetryAttempt(joinPoint, retry, retryNumber, 0L, throwable));
					throw throwable;
				}
				retryNumber++;
				final long delayMillis = delayMillis(retryNumber, retry);
				logRetry(new RetryAttempt(joinPoint, retry, retryNumber, delayMillis, throwable));
				waitForRetry(delayMillis);
			}
		}
	}

	/** 호출자의 컨텍스트 정보를 전파한 가상 스레드에서 비동기 재시도를 수행합니다. */
	private CompletableFuture<Object> retryAsync(
		final ProceedingJoinPoint joinPoint,
		final RetryableOperation retry
	) {
		validateAsyncReturnType(joinPoint);
		final Object contextSnapshot = retryContextPropagator.capture();
		final AsyncRetryRequest request = new AsyncRetryRequest(joinPoint, retry, contextSnapshot);
		return CompletableFuture.supplyAsync(() -> {
			try {
				return retryAsyncUntilComplete(request);
			} catch (final RuntimeException exception) {
				throw exception;
			} catch (final Throwable throwable) {
				throw new CompletionException(throwable);
			}
		}, retryExecutor);
	}

	/** 비동기 API의 Future 완료 결과를 기준으로 성공 또는 재시도를 결정합니다. */
	private Object retryAsyncUntilComplete(final AsyncRetryRequest request) throws Throwable {
		int retryNumber = 0;
		while (true) {
			try {
				final Object result = proceedWithContext(
					request.joinPoint(), request.contextSnapshot(), retryNumber);
				return ((CompletableFuture<?>)result).join();
			} catch (final Throwable throwable) {
				if (isRetryExhausted(retryNumber, request.retry()) || !isRetryable(throwable, request.retry())) {
					logFinalFailure(new RetryAttempt(request.joinPoint(), request.retry(), retryNumber, 0L, throwable));
					throw throwable;
				}
				retryNumber++;
				final long delayMillis = delayMillis(retryNumber, request.retry());
				logRetry(new RetryAttempt(request.joinPoint(), request.retry(), retryNumber, delayMillis, throwable));
				waitForRetry(delayMillis);
			}
		}
	}

	/** 비동기 작업 스레드에 호출 시점의 컨텍스트를 전파합니다. */
	private Object proceedWithContext(
		final ProceedingJoinPoint joinPoint,
		final Object contextSnapshot,
		final int retryNumber
	)
		throws Throwable {
		return retryContextPropagator.proceed(contextSnapshot, () -> proceedWithAttempt(joinPoint, retryNumber));
	}

	/** AOP 내부 실행에 현재 재시도 번호를 노출합니다. */
	private Object proceedWithAttempt(final ProceedingJoinPoint joinPoint, final int retryNumber) throws Throwable {
		RetryAttemptContext.push(retryNumber);
		try {
			return joinPoint.proceed();
		} finally {
			RetryAttemptContext.pop();
		}
	}

	/** 어노테이션의 횟수와 지연 설정을 검증합니다. */
	private void validate(final RetryableOperation retry) {
		if (hasInvalidRetryConfiguration(retry)) {
			throw new RetryException(RETRY_CONFIGURATION_INVALID);
		}
	}

	private boolean hasInvalidRetryConfiguration(final RetryableOperation retry) {
		return hasInvalidRetryCount(retry)
			|| hasInvalidImmediateRetryCount(retry)
			|| hasInvalidDelay(retry)
			|| hasNoRetryTarget(retry);
	}

	private boolean hasInvalidRetryCount(final RetryableOperation retry) {
		return retry.retryCount() < RetryableOperation.UNLIMITED
			|| (isUnlimited(retry) && retry.mode() != RetryExecutionMode.ASYNC);
	}

	private boolean hasInvalidImmediateRetryCount(final RetryableOperation retry) {
		return retry.immediateRetryCount() < 0
			|| (!isUnlimited(retry) && retry.immediateRetryCount() > retry.retryCount());
	}

	private boolean hasInvalidDelay(final RetryableOperation retry) {
		return retry.initialDelayMillis() < 0
			|| retry.delayMultiplier() < 1.0
			|| retry.maxDelayMillis() < retry.initialDelayMillis();
	}

	private boolean hasNoRetryTarget(final RetryableOperation retry) {
		return !retry.retryOnAnyException()
			&& retry.retryableStatusCodes().length == 0
			&& retry.retryableExceptions().length == 0;
	}

	private boolean isUnlimited(final RetryableOperation retry) {
		return retry.retryCount() == RetryableOperation.UNLIMITED;
	}

	/** 비동기 재시도 함수가 CompletableFuture 반환 계약을 지키는지 검증합니다. */
	private void validateAsyncReturnType(final ProceedingJoinPoint joinPoint) {
		final MethodSignature signature = (MethodSignature)joinPoint.getSignature();
		if (!CompletableFuture.class.isAssignableFrom(signature.getReturnType())) {
			throw new RetryException(ASYNC_RETRY_RETURN_TYPE_INVALID);
		}
	}

	/** 유한 재시도의 허용 횟수가 모두 소진되었는지 확인합니다. */
	private boolean isRetryExhausted(final int retryNumber, final RetryableOperation retry) {
		return retry.retryCount() != RetryableOperation.UNLIMITED && retryNumber >= retry.retryCount();
	}

	/** 원인 예외에 포함된 HTTP 상태 코드가 재시도 대상인지 확인합니다. */
	private boolean isRetryable(final Throwable throwable, final RetryableOperation retry) {
		if (retry.retryOnAnyException()) {
			return true;
		}
		final int statusCode = findStatusCode(throwable);
		if (statusCode != -1) {
			return Arrays.stream(retry.retryableStatusCodes()).anyMatch(candidate -> candidate == statusCode);
		}
		return hasRetryableException(throwable, retry.retryableExceptions());
	}

	/** 원인 예외 체인에 설정된 재시도 대상 예외 타입이 있는지 확인합니다. */
	private boolean hasRetryableException(
		final Throwable throwable,
		final Class<? extends Throwable>[] retryableExceptions
	) {
		Throwable current = throwable;
		while (current != null) {
			for (Class<? extends Throwable> retryableException : retryableExceptions) {
				if (retryableException.isInstance(current)) {
					return true;
				}
			}
			current = current.getCause();
		}
		return false;
	}

	/** 중첩된 원인 예외에서 HTTP 응답 상태 코드를 찾습니다. */
	private int findStatusCode(final Throwable throwable) {
		Throwable current = throwable;
		while (current != null) {
			if (current instanceof RestClientResponseException responseException) {
				return responseException.getStatusCode().value();
			}
			current = current.getCause();
		}
		return -1;
	}

	/** 즉시 재시도 횟수 이후부터 지수 백오프 지연 시간을 계산합니다. */
	private long delayMillis(final int retryNumber, final RetryableOperation retry) {
		if (retryNumber <= retry.immediateRetryCount()) {
			return 0L;
		}
		final int delayedRetryIndex = retryNumber - retry.immediateRetryCount() - 1;
		final double calculatedDelay = retry.initialDelayMillis()
			* Math.pow(retry.delayMultiplier(), delayedRetryIndex);
		return Math.min(retry.maxDelayMillis(), Math.round(calculatedDelay));
	}

	/** 재시도 대상 상태와 다음 호출의 대기 시간을 기록합니다. */
	private void logRetry(final RetryAttempt attempt) {
		log.warn("Retryable operation failed and will be retried. method={}, retry={}/{}, delayMs={}, status={}, "
				+ "exception={}, errorCode={}, rootCause={}, message={}",
			attempt.joinPoint().getSignature().toShortString(), attempt.retryNumber(), retryLimit(attempt.retry()),
			attempt.delayMillis(), status(findStatusCode(attempt.throwable())), attempt.throwable().getClass().getName(),
			findErrorCode(attempt.throwable()), rootCause(attempt.throwable()).getClass().getName(),
			rootCause(attempt.throwable()).getMessage());
	}

	/** 재시도 불가능 또는 횟수 소진으로 중단되는 실제 예외를 기록합니다. */
	private void logFinalFailure(final RetryAttempt attempt) {
		log.error("Retryable operation stopped. method={}, retry={}/{}, status={}, exception={}, errorCode={}, "
				+ "rootCause={}, message={}",
			attempt.joinPoint().getSignature().toShortString(), attempt.retryNumber(), retryLimit(attempt.retry()),
			status(findStatusCode(attempt.throwable())), attempt.throwable().getClass().getName(),
			findErrorCode(attempt.throwable()), rootCause(attempt.throwable()).getClass().getName(),
			rootCause(attempt.throwable()).getMessage(), attempt.throwable());
	}

	/** 무제한 재시도 설정을 로그에서 식별 가능한 문자열로 변환합니다. */
	private String retryLimit(final RetryableOperation retry) {
		return retry.retryCount() == RetryableOperation.UNLIMITED
			? "UNLIMITED"
			: String.valueOf(retry.retryCount());
	}

	/** HTTP 상태가 없는 예외를 N/A로 표시합니다. */
	private String status(final int statusCode) {
		return statusCode == -1 ? "N/A" : String.valueOf(statusCode);
	}

	/** 프로젝트 공통 예외 체인에서 9자리 에러 코드를 찾습니다. */
	private String findErrorCode(final Throwable throwable) {
		Throwable current = throwable;
		while (current != null) {
			if (current instanceof GlobalException globalException) {
				return globalException.getCode();
			}
			current = current.getCause();
		}
		return "N/A";
	}

	/** 가장 안쪽 원인 예외를 반환합니다. */
	private Throwable rootCause(final Throwable throwable) {
		Throwable current = throwable;
		while (current.getCause() != null) {
			current = current.getCause();
		}
		return current;
	}

	/** 다음 재시도까지 대기하고 인터럽트 상태를 보존합니다. */
	private void waitForRetry(final long delayMillis) {
		if (delayMillis == 0L) {
			return;
		}
		try {
			retrySleeper.sleep(delayMillis);
		} catch (final InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new RetryException(RETRY_WAIT_INTERRUPTED, exception);
		}
	}

	/** 비동기 재시도에 필요한 호출 지점, 정책과 컨텍스트 스냅샷을 묶습니다. */
	private record AsyncRetryRequest(
		ProceedingJoinPoint joinPoint,
		RetryableOperation retry,
		Object contextSnapshot
	) {
	}

	/** 재시도 로그 한 건에 필요한 정책과 실행 상태를 묶습니다. */
	private record RetryAttempt(
		ProceedingJoinPoint joinPoint,
		RetryableOperation retry,
		int retryNumber,
		long delayMillis,
		Throwable throwable
	) {
	}
}
