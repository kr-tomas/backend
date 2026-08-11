package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.retry.annotation.RetryableOperation.*;

import java.util.concurrent.CompletableFuture;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.retry.RetryExecutionMode;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ReliableEventPublisher {
	private final ApplicationEventPublisher eventPublisher;

	/** 완료 결과가 필요한 이벤트를 현재 스레드에서 유한 횟수만큼 재시도하여 발행합니다. */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.EVENT_PUBLISHER, propagation = EventTracePropagation.REQUIRED)
	public void publish(final Object event) {
		eventPublisher.publishEvent(event);
	}

	/** 응답을 기다리지 않고 최대 5회까지 재시도하여 이벤트를 발행합니다. */
	@RetryableOperation(
		retryCount = DEFAULT_RETRY_COUNT,
		retryableExceptions = RestClientException.class,
		mode = RetryExecutionMode.ASYNC
	)
	@EventTracked(serviceCode = EventServiceCode.EVENT_PUBLISHER, propagation = EventTracePropagation.REQUIRED)
	public CompletableFuture<Void> publishAsync(final Object event) {
		eventPublisher.publishEvent(event);
		return CompletableFuture.completedFuture(null);
	}

	/** 최종 전달이 우선인 이벤트를 비동기 무제한 재시도 방식으로 발행합니다. */
	@RetryableOperation(
		retryCount = UNLIMITED,
		retryableExceptions = RestClientException.class,
		mode = RetryExecutionMode.ASYNC
	)
	@EventTracked(serviceCode = EventServiceCode.EVENT_PUBLISHER, propagation = EventTracePropagation.REQUIRED)
	public CompletableFuture<Void> publishAsyncUnlimited(final Object event) {
		eventPublisher.publishEvent(event);
		return CompletableFuture.completedFuture(null);
	}
}
