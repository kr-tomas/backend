package kr.ai.tomas.trading.adapter.out.broker.toss.balance;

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
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.common.currency.Currency;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossBalanceAdapterTest {
	@InjectMocks
	private TossBalanceAdapter tossBalanceAdapter;

	@Mock
	private TossBalanceClient tossBalanceClient;

	@Mock
	private TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 인증 토큰으로 토스증권 잔액을 조회하고 애플리케이션 결과를 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권의 매수 가능 금액을 반환한다")
	void 토스증권의_매수_가능_금액을_반환한다() {
		/* given */
		FindBalanceCommand command = new FindBalanceCommand(Broker.TOSS, 1, Currency.KRW);
		AuthTokenResult authToken = new AuthTokenResult(
			Broker.TOSS,
			"access-token",
			"Bearer",
			LocalDateTime.now().plusHours(1)
		);
		TossBalanceResponse response = mock(TossBalanceResponse.class);
		TossBalanceRequest request = new TossBalanceRequest(authToken.accessToken(), 1, Currency.KRW);
		BalanceResult expected = new BalanceResult(Broker.TOSS, Currency.KRW, new BigDecimal("150000.00"));
		when(tossBrokerAuthTokenProvider.provider()).thenReturn(authToken);
		when(tossBalanceClient.findBalance(request)).thenReturn(response);
		when(response.toResult()).thenReturn(expected);
		log.info("토스증권 잔액 어댑터를 테스트합니다. accountSequence={}, currency={}",
			command.accountSequence(), command.currency());

		/* when */
		BalanceResult actual = tossBalanceAdapter.findBalance(command);
		log.info("토스증권 잔액 변환 결과입니다. currency={}, cashBuyingPower={}",
			actual.currency(), actual.cashBuyingPower());

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(tossBrokerAuthTokenProvider).provider();
		verify(tossBalanceClient).findBalance(request);
		verify(response).toResult();
	}
}
