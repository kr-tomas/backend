package kr.ai.tomas.common.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.retry.RetryExecutionMode;

class ReliableEventPublisherTest {
	@Test
	void 동기와_유한_및_무제한_비동기_이벤트를_위임하여_발행한다() {
		final ApplicationEventPublisher delegate = mock(ApplicationEventPublisher.class);
		final ReliableEventPublisher publisher = new ReliableEventPublisher(delegate);
		final Object syncEvent = new Object();
		final Object limitedAsyncEvent = new Object();
		final Object unlimitedAsyncEvent = new Object();

		publisher.publish(syncEvent);
		assertThat(publisher.publishAsync(limitedAsyncEvent)).isCompletedWithValue(null);
		assertThat(publisher.publishAsyncUnlimited(unlimitedAsyncEvent)).isCompletedWithValue(null);

		verify(delegate).publishEvent(syncEvent);
		verify(delegate).publishEvent(limitedAsyncEvent);
		verify(delegate).publishEvent(unlimitedAsyncEvent);
	}

	@Test
	void 비동기_발행은_유한_재시도와_무제한_재시도_정책을_분리한다() throws NoSuchMethodException {
		final Method limitedMethod = ReliableEventPublisher.class.getMethod("publishAsync", Object.class);
		final Method unlimitedMethod = ReliableEventPublisher.class.getMethod("publishAsyncUnlimited", Object.class);
		final RetryableOperation limited = limitedMethod.getAnnotation(RetryableOperation.class);
		final RetryableOperation unlimited = unlimitedMethod.getAnnotation(RetryableOperation.class);

		assertThat(limited.retryCount()).isEqualTo(RetryableOperation.DEFAULT_RETRY_COUNT);
		assertThat(limited.mode()).isEqualTo(RetryExecutionMode.ASYNC);
		assertThat(unlimited.retryCount()).isEqualTo(RetryableOperation.UNLIMITED);
		assertThat(unlimited.mode()).isEqualTo(RetryExecutionMode.ASYNC);
	}
}
