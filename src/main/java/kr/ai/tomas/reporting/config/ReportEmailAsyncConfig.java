package kr.ai.tomas.reporting.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 리포트 이메일 발송용 비동기 실행기를 구성합니다. */
@Configuration
public class ReportEmailAsyncConfig {
	/** 리포트 이메일 작업마다 가상 스레드를 생성하는 실행기를 제공합니다. */
	@Bean(name = "reportEmailExecutor", destroyMethod = "close")
	public ExecutorService reportEmailExecutor() {
		return Executors.newThreadPerTaskExecutor(
			Thread.ofVirtual().name("report-email-", 0).factory());
	}
}
