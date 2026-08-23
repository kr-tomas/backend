package kr.ai.tomas.eventlog.config;

import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextClosedEvent;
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
	public ThreadPoolTaskExecutor eventLogTaskExecutor() {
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

	/**
	 * 컨텍스트 종료 시점에 남은 이벤트 로그를 모두 저장합니다.
	 *
	 * <p>{@code waitForTasksToCompleteOnShutdown} 실행기는 Bean 파괴 단계에서 종료되므로
	 * DataSource보다 늦게 종료되면 대기 중인 로그가 닫힌 커넥션으로 저장을 시도한다.
	 * Bean 파괴보다 먼저 발생하는 컨텍스트 종료 이벤트에서 큐를 비워 순서를 보장한다.
	 */
	@Bean
	public ApplicationListener<ContextClosedEvent> eventLogTaskExecutorDrainer(
		final ThreadPoolTaskExecutor eventLogTaskExecutor) {
		return event -> eventLogTaskExecutor.shutdown();
	}

	/** 이벤트 로그 저장 실패가 비즈니스 오류처럼 보이지 않도록 경고 한 줄로 남깁니다. */
	@Override
	public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
		return (throwable, method, arguments) -> log.warn("Event log persistence failed. method={}, cause={}: {}",
			method.getName(), throwable.getClass().getSimpleName(), throwable.getMessage());
	}
}
