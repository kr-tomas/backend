package kr.ai.tomas.analysis.adapter.out.fearandgreedindex;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.analysis.adapter.out.fearandgreedindex.config.CnnProperties;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class CnnClientTest {
	@Mock
	private RestTemplate restTemplate;
	@Mock
	private CnnProperties properties;
	@InjectMocks
	private CnnClient cnnClient;

	/**
	 * CNN API에 브라우저 요청 헤더를 전달하고 공포·탐욕 지수 응답을 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("CNN 공포·탐욕 지수 API를 호출한다")
	void CNN_공포_탐욕_지수_API를_호출한다() {
		/* given */
		String baseUrl = "https://production.dataviz.cnn.io";
		String path = "/index/fearandgreed/graphdata";
		CnnFearAndGreedIndexResponse expectedResponse = mock(CnnFearAndGreedIndexResponse.class);
		when(properties.getBaseUrl()).thenReturn(baseUrl);
		when(properties.getFearAndGreedIndexPath()).thenReturn(path);
		when(restTemplate.exchange(
			eq(baseUrl + path),
			eq(HttpMethod.GET),
			org.mockito.ArgumentMatchers.<HttpEntity<Void>>any(),
			eq(CnnFearAndGreedIndexResponse.class)
		)).thenReturn(ResponseEntity.ok(expectedResponse));
		log.info("CNN 공포·탐욕 지수 조회를 테스트합니다. endpoint={}", baseUrl + path);

		/* when */
		CnnFearAndGreedIndexResponse actual = cnnClient.findFearAndGreedIndex();

		/* then */
		assertThat(actual).isEqualTo(expectedResponse);
		ArgumentCaptor<HttpEntity<Void>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
		verify(restTemplate).exchange(
			eq(baseUrl + path),
			eq(HttpMethod.GET),
			entityCaptor.capture(),
			eq(CnnFearAndGreedIndexResponse.class)
		);
		HttpHeaders headers = entityCaptor.getValue().getHeaders();
		assertThat(headers.getFirst(HttpHeaders.ACCEPT_LANGUAGE))
			.isEqualTo("ko-KR,ko;q=0.9,en-US;q=0.8,en;q=0.7");
		assertThat(headers.getAccept()).contains(org.springframework.http.MediaType.APPLICATION_JSON);
		log.info("CNN 요청 헤더를 검증했습니다. hasAcceptLanguage={}, acceptsJson={}",
			headers.containsHeader(HttpHeaders.ACCEPT_LANGUAGE),
			headers.getAccept().contains(org.springframework.http.MediaType.APPLICATION_JSON));
	}
}
