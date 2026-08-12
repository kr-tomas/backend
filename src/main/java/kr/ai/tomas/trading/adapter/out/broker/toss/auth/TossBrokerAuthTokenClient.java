package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossRestTemplateConfig.*;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;

@Client
public class TossBrokerAuthTokenClient {
	private static final String GRANT_TYPE = "client_credentials";

	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;
	private final TossErrorTranslator errorTranslator;

	/**
	 * 토스증권 토큰 발급 Client를 생성합니다.
	 *
	 * @param restTemplate 토스증권 조회 전용 RestTemplate
	 * @param properties 토스증권 연동 설정
	 * @param errorTranslator 토스증권 오류 변환기
	 */
	public TossBrokerAuthTokenClient(
		@Qualifier(QUERY_REST_TEMPLATE) final RestTemplate restTemplate,
		final TossBrokerProperties properties,
		final TossErrorTranslator errorTranslator
	) {
		this.restTemplate = restTemplate;
		this.properties = properties;
		this.errorTranslator = errorTranslator;
	}

	/**
	 * 클라이언트 자격 증명 방식으로 토스증권 액세스 토큰을 요청합니다.
	 *
	 * @param clientId 토스증권 API 클라이언트 식별자
	 * @param clientSecret 토스증권 API 클라이언트 비밀키
	 * @return 토스증권 토큰 발급 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 토스증권 API 호출이 실패한 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossIssueAuthTokenResponse issue(
		final String clientId,
		final String clientSecret
	) {
		try {
			final ResponseEntity<TossIssueAuthTokenResponse> responseEntity = restTemplate.postForEntity(
				properties.getBaseUrl() + properties.getIssueTokenPath(),
				formRequestEntity(clientId, clientSecret),
				TossIssueAuthTokenResponse.class
			);

			return Objects.requireNonNull(responseEntity.getBody());
		} catch (RestClientException exception) {
			throw errorTranslator.translate(exception);
		}
	}

	/**
	 * 클라이언트 자격 증명을 담은 폼 요청 엔티티를 생성합니다.
	 *
	 * @param clientId 토스증권 API 클라이언트 식별자
	 * @param clientSecret 토스증권 API 클라이언트 비밀키
	 * @return 폼 요청 엔티티
	 */
	private HttpEntity<MultiValueMap<String, String>> formRequestEntity(
		final String clientId,
		final String clientSecret
	) {
		final HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

		final MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
		body.add("grant_type", GRANT_TYPE);
		body.add("client_id", clientId);
		body.add("client_secret", clientSecret);

		return new HttpEntity<>(body, headers);
	}
}
