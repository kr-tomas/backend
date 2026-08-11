package kr.ai.tomas.eventlog.config;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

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

}
