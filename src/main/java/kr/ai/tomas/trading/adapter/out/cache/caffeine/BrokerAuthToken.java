package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class BrokerAuthToken {
	private final String accessToken;
	private final String tokenType;
	private final LocalDateTime expiresIn;

	public boolean isExpired() {
		return LocalDateTime.now().isAfter(expiresIn);
	}
}