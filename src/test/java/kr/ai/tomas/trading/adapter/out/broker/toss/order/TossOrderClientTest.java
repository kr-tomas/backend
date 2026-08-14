package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.TossAccountScopedRequest;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;

class TossOrderClientTest {
	@Test
	void 계좌_헤더와_주문_본문으로_토스증권_주문을_요청한다() {
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final TossBrokerProperties properties = mock(TossBrokerProperties.class);
		final TossOrderClient client = new TossOrderClient(restTemplate, properties,
			new TossRequestFactory(), new TossOrderApiExecutor(new TossErrorTranslator()));
		final TossOrderResponse expected = new TossOrderResponse(
			new TossOrderResponse.TossOrder("broker-order-1", "order-001"));
		when(properties.getBaseUrl()).thenReturn("https://openapi.tossinvest.com");
		when(properties.getOrderPath()).thenReturn("/api/v1/orders");
		when(restTemplate.exchange(eq("https://openapi.tossinvest.com/api/v1/orders"),
			eq(HttpMethod.POST), any(HttpEntity.class), eq(TossOrderResponse.class)))
			.thenReturn(ResponseEntity.ok(expected));

		final TossOrderResponse actual = client.placeOrder(new TossAccountScopedRequest("token", 1),
			new TossOrderRequest("order-001", "005930", "BUY", "LIMIT", "1", "70000"));

		assertThat(actual).isSameAs(expected);
	}
}
