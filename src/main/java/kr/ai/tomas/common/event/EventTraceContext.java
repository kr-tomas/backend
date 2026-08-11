package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

import org.springframework.stereotype.Component;

import kr.ai.tomas.common.event.exception.EventException;
import kr.ai.tomas.common.retry.RetryContextPropagator;

@Component
public class EventTraceContext implements RetryContextPropagator {
	private final ThreadLocal<Deque<EventTrace>> traces = ThreadLocal.withInitial(ArrayDeque::new);

	/**
	 * 현재 실행 중인 이벤트 추적 정보를 반환합니다.
	 *
	 * @return 현재 이벤트 추적 정보
	 */
	public EventTrace current() {
		return find().orElseThrow(() -> new EventException(EVENT_TRACE_CONTEXT_NOT_FOUND));
	}

	/**
	 * 현재 실행 중인 이벤트 추적 정보를 선택적으로 반환합니다.
	 *
	 * @return 현재 이벤트 추적 정보
	 */
	public Optional<EventTrace> find() {
		return Optional.ofNullable(traces.get().peek());
	}

	/** Aspect가 관리할 이벤트 추적 정보를 현재 스레드 스택에 추가합니다. */
	public void push(final EventTrace trace) {
		traces.get().push(trace);
	}

	/** 현재 이벤트 추적 정보를 제거하고 빈 스레드 컨텍스트를 정리합니다. */
	public void pop() {
		final Deque<EventTrace> stack = traces.get();
		stack.pop();
		if (stack.isEmpty()) {
			traces.remove();
		}
	}

	/** 비동기 재시도에 전달할 현재 이벤트 추적 정보를 캡처합니다. */
	@Override
	public Object capture() {
		return find().orElse(null);
	}

	/** 캡처한 이벤트 추적 정보를 현재 스레드에 적용하고 재시도 대상을 실행합니다. */
	@Override
	public Object proceed(final Object snapshot, final RetryInvocation invocation) throws Throwable {
		if (!(snapshot instanceof EventTrace trace)) {
			return invocation.proceed();
		}
		push(trace);
		try {
			return invocation.proceed();
		} finally {
			pop();
		}
	}
}
