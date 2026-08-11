package kr.ai.tomas.common.retry;

@FunctionalInterface
public interface RetrySleeper {
	/** 지정한 시간 동안 다음 재시도를 대기합니다. */
	void sleep(long delayMillis) throws InterruptedException;
}
