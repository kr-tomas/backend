package kr.ai.tomas.common.retry;

import java.util.ArrayDeque;
import java.util.Deque;

/** 현재 스레드에서 실행 중인 재시도 번호를 제공합니다. 최초 호출은 0입니다. */
public final class RetryAttemptContext {
	private static final ThreadLocal<Deque<Integer>> ATTEMPTS = ThreadLocal.withInitial(ArrayDeque::new);

	private RetryAttemptContext() {
	}

	public static int current() {
		return ATTEMPTS.get().isEmpty() ? 0 : ATTEMPTS.get().peek();
	}

	static void push(final int attempt) {
		ATTEMPTS.get().push(attempt);
	}

	static void pop() {
		final Deque<Integer> attempts = ATTEMPTS.get();
		attempts.pop();
		if (attempts.isEmpty()) {
			ATTEMPTS.remove();
		}
	}
}
