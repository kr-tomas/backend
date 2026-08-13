package kr.ai.tomas.trading.adapter.out.broker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

/**
 * 증권사 공통 연동 설정입니다.
 *
 * <p>주문 실행 여부와 호출 타임아웃은 증권사가 늘어나도 환경변수가 함께 늘어나지 않도록 증권사 공통 값으로 관리합니다.
 * 증권사마다 값이 달라져야 하는 시점에 해당 증권사 전용 설정으로 분리합니다.
 */
@Getter
@Configuration
public class BrokerProperties {
	@Value("${broker.order.enabled:false}")
	private boolean orderEnabled;

	@Value("${broker.timeout.connect-millis:3000}")
	private long connectTimeoutMillis;
	@Value("${broker.timeout.read-millis:10000}")
	private long readTimeoutMillis;
	@Value("${broker.timeout.order-read-millis:15000}")
	private long orderReadTimeoutMillis;
}
