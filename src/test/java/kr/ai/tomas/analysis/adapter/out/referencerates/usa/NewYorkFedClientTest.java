package kr.ai.tomas.analysis.adapter.out.referencerates.usa;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.analysis.adapter.out.referencerates.config.NewYorkFedProperties;
import kr.ai.tomas.analysis.domain.type.ReferenceRateType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class NewYorkFedClientTest {
	/**
	 * 요청 URL과 헤더를 전달하고 뉴욕 연준 기준금리 응답을 매핑하는지 검증합니다.
	 */
	@Test
	void 뉴욕_연준의_최신_기준금리를_조회한다() {
		/* given */
		final String baseUrl = "https://markets.newyorkfed.org";
		final String path = "/api/rates/all/latest.json";
		final RestTemplate restTemplate = new RestTemplate();
		final MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
		final NewYorkFedProperties properties = mock(NewYorkFedProperties.class);
		when(properties.getBaseUrl()).thenReturn(baseUrl);
		when(properties.getLatestReferenceRatesPath()).thenReturn(path);
		server.expect(requestTo(baseUrl + path))
			.andExpect(header("Accept", MediaType.APPLICATION_JSON_VALUE))
			.andRespond(withSuccess("""
				{"refRates":[{"effectiveDate":"2026-08-06","type":"SOFR","percentRate":3.65,
				"percentPercentile1":3.61,"percentPercentile25":3.63,"percentPercentile75":3.70,
				"percentPercentile99":3.73,"volumeInBillions":3055,"revisionIndicator":""}]}
				""", MediaType.APPLICATION_JSON));
		log.info("Testing New York Fed reference rates client. endpoint={}", baseUrl + path);

		/* when */
		final NewYorkFedReferenceRatesResponse response =
			new NewYorkFedClient(restTemplate, properties).findReferenceRates();
		final BigDecimal actualRate = response.refRates().getFirst().percentRate();
		log.info("New York Fed client result. rateCount={}, type={}, percentRate={}",
			response.refRates().size(), response.refRates().getFirst().type(), actualRate);

		/* then */
		assertThat(response.refRates()).hasSize(1);
		assertThat(response.refRates().getFirst().type()).isEqualTo(ReferenceRateType.SOFR);
		assertThat(actualRate).isEqualByComparingTo(new BigDecimal("3.65"));
		server.verify();
	}
}
