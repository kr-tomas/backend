package kr.ai.tomas.trading.adapter.out.broker.toss.exchangerate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindExchangeRateCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.ExchangeRateResult;
import kr.ai.tomas.trading.domain.type.Broker;

@ExtendWith(MockitoExtension.class)
class TossExchangeRateAdapterTest {
	@InjectMocks
	private TossExchangeRateAdapter tossExchangeRateAdapter;

	@Mock
	private TossExchangeRateClient tossExchangeRateClient;

	@Mock
	private TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	@Test
	@DisplayName("토스증권의 두 통화 사이 환율을 반환한다")
	void 토스증권의_두_통화_사이_환율을_반환한다() {
		/* given */
		final OffsetDateTime dateTime = OffsetDateTime.now();
		final FindExchangeRateCommand command =
			new FindExchangeRateCommand(Broker.TOSS, Currency.USD, Currency.KRW, dateTime);
		final AuthTokenResult authToken = new AuthTokenResult(
			Broker.TOSS, "access-token", "Bearer", LocalDateTime.now().plusHours(1));
		final TossExchangeRateResponse response = mock(TossExchangeRateResponse.class);
		final TossExchangeRateRequest request =
			new TossExchangeRateRequest(authToken.accessToken(), Currency.USD, Currency.KRW, dateTime);
		final ExchangeRateResult expected = new ExchangeRateResult(
			Broker.TOSS, Currency.USD, Currency.KRW,
			new BigDecimal("1380.5"), new BigDecimal("1375"), new BigDecimal("40"), "UP",
			dateTime, dateTime.plusMinutes(1));
		when(tossBrokerAuthTokenProvider.provider()).thenReturn(authToken);
		when(tossExchangeRateClient.findExchangeRate(request)).thenReturn(response);
		when(response.toResult()).thenReturn(expected);

		/* when */
		final ExchangeRateResult actual = tossExchangeRateAdapter.findExchangeRate(command);

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(tossBrokerAuthTokenProvider).provider();
		verify(tossExchangeRateClient).findExchangeRate(request);
		verify(response).toResult();
	}
}
