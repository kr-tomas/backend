package kr.ai.tomas.trading.adapter.out.broker.toss.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.config.BrokerProperties;
import lombok.RequiredArgsConstructor;

/**
 * 토스증권 전용 {@link RestTemplate} 빈을 제공합니다.
 *
 * <p>공용 {@code restTemplate}에는 타임아웃이 없어 주문 응답이 지연될 때 결과 불확실 상황을 감지할 수 없습니다.
 * 다른 모듈에 영향을 주지 않도록 토스 연동 전용 빈을 분리하고, 주문 API는 더 긴 읽기 타임아웃을 사용합니다.
 * 타임아웃 값은 증권사 공통 설정을 사용합니다.
 */
@Configuration
@RequiredArgsConstructor
public class TossRestTemplateConfig {
	public static final String QUERY_REST_TEMPLATE = "tossRestTemplate";
	public static final String ORDER_REST_TEMPLATE = "tossOrderRestTemplate";

	private final BrokerProperties brokerProperties;

	/**
	 * 조회 API에 사용할 토스증권 전용 RestTemplate을 생성합니다.
	 *
	 * @return 조회용 RestTemplate
	 */
	@Bean(QUERY_REST_TEMPLATE)
	public RestTemplate tossRestTemplate() {
		return new RestTemplate(requestFactory(brokerProperties.getReadTimeoutMillis()));
	}

	/**
	 * 주문 API에 사용할 토스증권 전용 RestTemplate을 생성합니다.
	 *
	 * @return 주문용 RestTemplate
	 */
	@Bean(ORDER_REST_TEMPLATE)
	public RestTemplate tossOrderRestTemplate() {
		return new RestTemplate(requestFactory(brokerProperties.getOrderReadTimeoutMillis()));
	}

	/**
	 * 지정한 읽기 타임아웃을 가진 요청 팩토리를 생성합니다.
	 *
	 * @param readTimeout 읽기 타임아웃 밀리초
	 * @return 요청 팩토리
	 */
	private SimpleClientHttpRequestFactory requestFactory(final long readTimeout) {
		final SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Duration.ofMillis(brokerProperties.getConnectTimeoutMillis()));
		factory.setReadTimeout(Duration.ofMillis(readTimeout));
		return factory;
	}
}
