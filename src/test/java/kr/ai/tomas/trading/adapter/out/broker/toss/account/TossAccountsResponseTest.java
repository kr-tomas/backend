package kr.ai.tomas.trading.adapter.out.broker.toss.account;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
class TossAccountsResponseTest {
	/**
	 * 토스증권 계좌 응답을 애플리케이션 브로커 계좌 결과로 변환하는지 검증합니다.
	 *
	 * @throws Exception JSON 역직렬화에 실패한 경우
	 */
	@Test
	@DisplayName("토스증권 계좌 응답을 브로커 계좌 결과로 변환한다")
	void 토스증권_계좌_응답을_브로커_계좌_결과로_변환한다() throws Exception {
		/* given */
		String responseBody = """
			{
			  "result": [
			    {
			      "accountNo": "12345678901",
			      "accountSeq": 1,
			      "accountType": "BROKERAGE"
			    }
			  ]
			}
			""";
		TossAccountsResponse response = new ObjectMapper().readValue(
			responseBody,
			TossAccountsResponse.class
		);
		log.info("토스증권 계좌 응답 변환을 테스트합니다. accountCount={}",
			response.tossAccounts().size());

		/* when */
		BrokerAccountsResult actual = response.toResult();
		log.info("변환된 브로커 계좌 결과입니다. broker={}, accountCount={}, accountSequence={}",
			actual.broker(), actual.account().size(), actual.account().getFirst().accountSequence());

		/* then */
		assertThat(actual.broker()).isEqualTo(Broker.TOSS);
		assertThat(actual.account()).hasSize(1);
		assertThat(actual.account().getFirst().accountNumber()).isEqualTo("12345678901");
		assertThat(actual.account().getFirst().accountSequence()).isEqualTo(1);
	}
}
