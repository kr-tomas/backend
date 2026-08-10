package kr.ai.tomas.eventlog.config;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@EnableAsync
@Configuration
public class EventLogAsyncConfig implements AsyncConfigurer {
	public static final String EVENT_LOG_TASK_EXECUTOR = "eventLogTaskExecutor";

	/** 이벤트 로그 저장을 비즈니스 스레드와 분리하는 순차 실행기를 구성합니다. */
	@Bean(name = EVENT_LOG_TASK_EXECUTOR)
	public Executor eventLogTaskExecutor() {
		final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(1);
		executor.setMaxPoolSize(1);
		executor.setQueueCapacity(10000);
		executor.setThreadNamePrefix("event-log-");
		executor.setWaitForTasksToCompleteOnShutdown(true);
		executor.setAwaitTerminationSeconds(10);
		executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
		executor.initialize();
		return executor;
	}

	/** 비동기 저장 중 발생한 예외를 애플리케이션 로그로 남깁니다. */
	@Override
	public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
		return (throwable, method, parameters) ->
			log.error("Asynchronous event log storage failed. method={}", method.toGenericString(), throwable);
	}
}
