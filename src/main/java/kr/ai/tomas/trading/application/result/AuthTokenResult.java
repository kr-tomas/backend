package kr.ai.tomas.trading.application.result;

import java.time.LocalDateTime;

import kr.ai.tomas.trading.domain.type.Broker;

public record AuthTokenResult(
	Broker broker,
	String accessToken,
	String tokenType,
	LocalDateTime expiresIn
) {
	public boolean isExpired() {
		return expiresIn == null || LocalDateTime.now().isAfter(expiresIn);
	}
}
