package kr.ai.tomas.trading.adapter.out.broker.toss.asset;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.common.currency.Currency;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
class TossHoldingAssetsResponseTest {
	/**
	 * 토스증권 JSON 응답을 보유 주식 조회 결과로 정확히 변환하는지 검증합니다.
	 *
	 * @throws Exception JSON 역직렬화에 실패한 경우
	 */
	@Test
	@DisplayName("토스증권 보유 주식 응답을 조회 결과로 변환한다")
	void 토스증권_보유_주식_응답을_조회_결과로_변환한다() throws Exception {
		/* given */
		String responseBody = """
			{"result":{
			  "totalPurchaseAmount":{"krw":"6500000","usd":"0"},
			  "marketValue":{
			    "amount":{"krw":"7200000","usd":"0"},
			    "amountAfterCost":{"krw":"7050000","usd":"0"}
			  },
			  "profitLoss":{
			    "amount":{"krw":"700000","usd":"0"},
			    "amountAfterCost":{"krw":"550000","usd":"0"},
			    "rate":"0.1077","rateAfterCost":"0.0846"
			  },
			  "dailyProfitLoss":{
			    "amount":{"krw":"100000","usd":"0"},"rate":"0.0059"
			  },
			  "items":[{
			    "symbol":"005930","name":"삼성전자","marketCountry":"KR","currency":"KRW",
			    "quantity":"100","lastPrice":"72000","averagePurchasePrice":"65000",
			    "marketValue":{"purchaseAmount":"6500000","amount":"7200000","amountAfterCost":"7050000"},
			    "profitLoss":{"amount":"700000","amountAfterCost":"550000","rate":"0.1077","rateAfterCost":"0.0846"},
			    "dailyProfitLoss":{"amount":"100000","rate":"0.0141"},
			    "cost":{"commission":"14400","tax":"135600"}
			  }]
			}}
			""";
		TossHoldingAssetsResponse response = new ObjectMapper().readValue(
			responseBody,
			TossHoldingAssetsResponse.class
		);
		log.info("토스증권 보유 주식 응답 변환을 테스트합니다. holdingCount={}",
			response.assets().items().size());

		/* when */
		HoldingAssetsResult actual = response.toResult();
		log.info("변환된 보유 주식 결과입니다. symbol={}, quantity={}, marketValue={}",
			actual.items().getFirst().symbol(),
			actual.items().getFirst().quantity(),
			actual.items().getFirst().marketValue().amount());

		/* then */
		assertThat(actual.broker()).isEqualTo(Broker.TOSS);
		assertThat(actual.totalPurchaseAmount().krw()).isEqualByComparingTo("6500000");
		assertThat(actual.marketValue().amountAfterCost().krw()).isEqualByComparingTo("7050000");
		assertThat(actual.profitLoss().rate()).isEqualByComparingTo("10.7");
		assertThat(actual.profitLoss().rateAfterCost()).isEqualByComparingTo("8.4");
		assertThat(actual.dailyProfitLoss().rate()).isEqualByComparingTo("0.5");
		assertThat(actual.items()).hasSize(1);
		assertThat(actual.items().getFirst().symbol()).isEqualTo("005930");
		assertThat(actual.items().getFirst().currency()).isEqualTo(Currency.KRW);
		assertThat(actual.items().getFirst().profitLoss().rate()).isEqualByComparingTo("10.7");
		assertThat(actual.items().getFirst().dailyProfitLoss().rate()).isEqualByComparingTo("1.4");
		assertThat(actual.items().getFirst().cost().tax()).isEqualByComparingTo("135600");
	}
}
