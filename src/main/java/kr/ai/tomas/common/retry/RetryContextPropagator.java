package kr.ai.tomas.common.retry;

/** 비동기 재시도 스레드에 호출 시점의 컨텍스트를 전달하는 확장 계약입니다. */
public interface RetryContextPropagator {
	/** 현재 스레드의 컨텍스트 스냅샷을 반환합니다. */
	Object capture();

	/** 캡처한 컨텍스트를 적용한 상태로 재시도 대상을 실행합니다. */
	Object proceed(Object snapshot, RetryInvocation invocation) throws Throwable;

	@FunctionalInterface
	interface RetryInvocation {
		Object proceed() throws Throwable;
	}
}
