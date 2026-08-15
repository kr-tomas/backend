package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.TossAccountScopedRequest;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.domain.type.Broker;

class TossOrderClientTest {
	@Test
	void 주문_목록_조회_조건과_커서를_전달한다() {
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final TossBrokerProperties properties = mock(TossBrokerProperties.class);
		final TossOrderClient client = client(restTemplate, properties);
		final TossOrdersResponse expected = new TossOrdersResponse(
			new TossOrdersResponse.Result(java.util.List.of(), null, false));
		when(properties.getBaseUrl()).thenReturn("https://openapi.tossinvest.com");
		when(properties.getOrderPath()).thenReturn("/api/v1/orders");
		when(restTemplate.exchange(contains("status=CLOSED"), eq(HttpMethod.GET), any(HttpEntity.class),
			eq(TossOrdersResponse.class))).thenReturn(ResponseEntity.ok(expected));

		final FindStockOrderCommand.Orders command = new FindStockOrderCommand.Orders(Broker.TOSS, "12345678", 1,
			FindStockOrderCommand.OrderLifecycle.CLOSED, null, LocalDate.of(2026, 8, 1),
			LocalDate.of(2026, 8, 15), null, null, null, "next", 50);

		assertThat(client.findOrders(new TossAccountScopedRequest("token", 1), command)).isSameAs(expected);
		verify(restTemplate).exchange(contains("cursor=next"), eq(HttpMethod.GET), any(HttpEntity.class),
			eq(TossOrdersResponse.class));
	}

	@Test
	void 주문_상세를_조회한다() {
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final TossBrokerProperties properties = mock(TossBrokerProperties.class);
		final TossOrderClient client = client(restTemplate, properties);
		final TossOrderDetailsResponse expected = new TossOrderDetailsResponse(null);
		when(properties.getBaseUrl()).thenReturn("https://openapi.tossinvest.com");
		when(properties.getFindOrderPath()).thenReturn("/api/v1/orders/{orderId}");
		when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class),
			eq(TossOrderDetailsResponse.class), eq("order-1"))).thenReturn(ResponseEntity.ok(expected));

		assertThat(client.findOrderForQuery(new TossAccountScopedRequest("token", 1), "order-1")).isSameAs(expected);
	}

	@Test
	void 계좌_헤더와_주문_본문으로_토스증권_주문을_요청한다() {
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final TossBrokerProperties properties = mock(TossBrokerProperties.class);
		final TossOrderClient client = new TossOrderClient(restTemplate, properties,
			new TossRequestFactory(), new TossOrderApiExecutor(new TossErrorTranslator()),
			new TossApiExecutor(new TossErrorTranslator()));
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

	@Test
	void 원주문을_조회한다() {
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final TossBrokerProperties properties = mock(TossBrokerProperties.class);
		final TossOrderClient client = client(restTemplate, properties);
		final TossOrderDetailsResponse expected = new TossOrderDetailsResponse(null);
		when(properties.getBaseUrl()).thenReturn("https://openapi.tossinvest.com");
		when(properties.getFindOrderPath()).thenReturn("/api/v1/orders/{orderId}");
		when(restTemplate.exchange(eq("https://openapi.tossinvest.com/api/v1/orders/{orderId}"),
			eq(HttpMethod.GET), any(HttpEntity.class), eq(TossOrderDetailsResponse.class), eq("order-1")))
			.thenReturn(ResponseEntity.ok(expected));

		assertThat(client.findOrder(new TossAccountScopedRequest("token", 1), "order-1")).isSameAs(expected);
	}

	@Test
	void 주문_정정을_요청한다() {
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final TossBrokerProperties properties = mock(TossBrokerProperties.class);
		final TossOrderClient client = client(restTemplate, properties);
		final TossOrderAmendmentResponse expected = new TossOrderAmendmentResponse(
			new TossOrderAmendmentResponse.TossOrder("amended-order"));
		when(properties.getBaseUrl()).thenReturn("https://openapi.tossinvest.com");
		when(properties.getModifyOrderPath()).thenReturn("/api/v1/orders/{orderId}/modify");
		when(restTemplate.exchange(eq("https://openapi.tossinvest.com/api/v1/orders/{orderId}/modify"),
			eq(HttpMethod.POST), any(HttpEntity.class), eq(TossOrderAmendmentResponse.class), eq("order-1")))
			.thenReturn(ResponseEntity.ok(expected));

		assertThat(client.amendOrder(new TossAccountScopedRequest("token", 1), "order-1",
			new TossOrderAmendmentRequest("LIMIT", "1", "70000"))).isSameAs(expected);
	}

	@Test
	void 주문_취소를_요청한다() {
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final TossBrokerProperties properties = mock(TossBrokerProperties.class);
		final TossOrderClient client = client(restTemplate, properties);
		final TossOrderCancellationResponse expected = new TossOrderCancellationResponse(
			new TossOrderCancellationResponse.TossOrder("cancelled-order"));
		when(properties.getBaseUrl()).thenReturn("https://openapi.tossinvest.com");
		when(properties.getCancelOrderPath()).thenReturn("/api/v1/orders/{orderId}/cancel");
		when(restTemplate.exchange(eq("https://openapi.tossinvest.com/api/v1/orders/{orderId}/cancel"),
			eq(HttpMethod.POST), any(HttpEntity.class), eq(TossOrderCancellationResponse.class), eq("order-1")))
			.thenReturn(ResponseEntity.ok(expected));

		assertThat(client.cancelOrder(new TossAccountScopedRequest("token", 1), "order-1",
			new TossOrderCancellationRequest("1"))).isSameAs(expected);
	}

	private TossOrderClient client(final RestTemplate restTemplate, final TossBrokerProperties properties) {
		return new TossOrderClient(restTemplate, properties,
			new TossRequestFactory(), new TossOrderApiExecutor(new TossErrorTranslator()),
			new TossApiExecutor(new TossErrorTranslator()));
	}
}
