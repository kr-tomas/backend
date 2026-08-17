package kr.ai.tomas.customer.adapter.in.api;

public final class CustomerRequest {
	private CustomerRequest() {
	}

	public record RegisterBroker(String brokerCode, String clientId, String clientSecret) {
	}

	public record ChangeScheduledJobSubscription(boolean enabled) {
	}
}
