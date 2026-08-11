package kr.ai.tomas.trading.adapter.out.broker.toss.asset;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossAssetAdapterTest {
	@InjectMocks
	private TossAssetAdapter tossAssetAdapter;

	@Mock
	private TossAssetClient tossAssetClient;

	@Mock
	private TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 인증 토큰으로 토스증권 보유 주식을 조회하고 결과를 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권의 보유 주식 결과를 반환한다")
	void 토스증권의_보유_주식_결과를_반환한다() {
		/* given */
		FindHoldingAssetsCommand command = new FindHoldingAssetsCommand(Broker.TOSS, 1, "005930");
		AuthTokenResult authToken = new AuthTokenResult(
			Broker.TOSS,
			"access-token",
			"Bearer",
			LocalDateTime.now().plusHours(1)
		);
		TossHoldingAssetsResponse response = mock(TossHoldingAssetsResponse.class);
		TossHoldingAssetsRequest request = new TossHoldingAssetsRequest(authToken.accessToken(), 1, "005930");
		HoldingAssetsResult expected = mock(HoldingAssetsResult.class);
		when(expected.items()).thenReturn(List.of());
		when(tossBrokerAuthTokenProvider.provider()).thenReturn(authToken);
		when(tossAssetClient.findHoldingAssets(request))
			.thenReturn(response);
		when(response.toResult()).thenReturn(expected);
		log.info("토스증권 보유 주식 어댑터를 테스트합니다. symbol={}", command.symbol());

		/* when */
		HoldingAssetsResult actual = tossAssetAdapter.findHoldingAssets(command);
		log.info("토스증권 보유 주식 변환 결과입니다. holdingCount={}", actual.items().size());

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(tossBrokerAuthTokenProvider).provider();
		verify(tossAssetClient).findHoldingAssets(request);
		verify(response).toResult();
	}
}
