package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TossIssueAuthTokenResponse(
	@JsonProperty("access_token")
	String accessToken,

	@JsonProperty("token_type")
	String tokenType,

	@JsonProperty("expires_in")
	long expiresIn
) {

	public TossAuthToken toTossAuthToken() {
		return new TossAuthToken(
			accessToken,
			expiresIn
		);
	}
}
