package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import java.time.LocalDateTime;

import kr.ai.tomas.trading.adapter.out.broker.BrokerAuthToken;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.Getter;

@Getter
public class TossAuthToken extends BrokerAuthToken {
	/**
	 * <a href="https://developers.tossinvest.com/docs/auth#tag/auth/issueoauth2token">토스증권 - OAuth2 액세스 토큰 발급</a>
	 *
	 * @param accessToken JWT 형식의 access token. 모든 API 요청의 Authorization: Bearer 헤더에 담습니다.
	 * @param expiresIn 토큰 만료까지 남은 초.
	 */
	protected TossAuthToken(String accessToken, long expiresIn) {
		/* tokenType은 항상 `Bearer` */
		super(accessToken, "Bearer", LocalDateTime.now().plusSeconds(expiresIn - 60));
	}

	public AuthTokenResult toResult() {
		return new AuthTokenResult(
			Broker.TOSS,
			getAccessToken(),
			getTokenType(),
			getExpiresIn()
		);
	}
}