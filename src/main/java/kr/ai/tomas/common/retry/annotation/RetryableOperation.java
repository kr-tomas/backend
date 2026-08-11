package kr.ai.tomas.common.retry.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import kr.ai.tomas.common.retry.RetryExecutionMode;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RetryableOperation {
	int UNLIMITED = -1;
	int DEFAULT_RETRY_COUNT = 5;

	int retryCount() default DEFAULT_RETRY_COUNT;

	int immediateRetryCount() default 2;

	long initialDelayMillis() default 1_000L;

	double delayMultiplier() default 2.0;

	long maxDelayMillis() default 30_000L;

	int[] retryableStatusCodes() default {429, 500};

	Class<? extends Throwable>[] retryableExceptions() default {};

	boolean retryOnAnyException() default false;

	RetryExecutionMode mode() default RetryExecutionMode.SYNC;
}
