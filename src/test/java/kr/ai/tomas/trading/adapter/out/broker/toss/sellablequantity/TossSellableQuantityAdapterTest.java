package kr.ai.tomas.trading.adapter.out.broker.toss.sellablequantity;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindSellableQuantityCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.SellableQuantityResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossSellableQuantityAdapterTest {
	@InjectMocks
	private TossSellableQuantityAdapter tossSellableQuantityAdapter;

	@Mock
	private TossSellableQuantityClient tossSellableQuantityClient;

	@Mock
	private TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 인증 토큰으로 토스증권 매도 가능 수량을 조회하고 애플리케이션 결과를 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권의 매도 가능 수량을 반환한다")
	void 토스증권의_매도_가능_수량을_반환한다() {
		/* given */
		Symbol symbol = new Symbol("005930");
		FindSellableQuantityCommand command = new FindSellableQuantityCommand(Broker.TOSS, 1, symbol);
		AuthTokenResult authToken = new AuthTokenResult(
			Broker.TOSS,
			"access-token",
			"Bearer",
			LocalDateTime.now().plusHours(1)
		);
		TossSellableQuantityResponse response = mock(TossSellableQuantityResponse.class);
		TossSellableQuantityRequest request =
			new TossSellableQuantityRequest(authToken.accessToken(), 1, symbol);
		SellableQuantityResult expected = new SellableQuantityResult(Broker.TOSS, symbol, new BigDecimal("100"));
		when(tossBrokerAuthTokenProvider.provider()).thenReturn(authToken);
		when(tossSellableQuantityClient.findSellableQuantity(request)).thenReturn(response);
		when(response.toResult(symbol)).thenReturn(expected);

		/* when */
		SellableQuantityResult actual = tossSellableQuantityAdapter.findSellableQuantity(command);

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(tossBrokerAuthTokenProvider).provider();
		verify(tossSellableQuantityClient).findSellableQuantity(request);
		verify(response).toResult(symbol);
	}
}
