package kr.ai.tomas.common.retry.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import kr.ai.tomas.common.retry.RetrySleeper;

@Configuration
public class RetryConfig {
	@Bean
	public RetrySleeper retrySleeper() {
		return Thread::sleep;
	}

	@Bean(name = "retryExecutor", destroyMethod = "close")
	public ExecutorService retryExecutor() {
		return Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("retry-operation-", 0).factory());
	}
}
