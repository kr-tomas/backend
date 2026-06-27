package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TossIssueAuthTokenRequest(
	@JsonProperty("grant_type")
	String grantType,

	@JsonProperty("client_id")
	String clientId,

	@JsonProperty("client_secret")
	String clientSecret
) {
}
