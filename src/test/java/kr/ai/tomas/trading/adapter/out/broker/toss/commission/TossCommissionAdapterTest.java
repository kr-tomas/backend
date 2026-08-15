package kr.ai.tomas.trading.adapter.out.broker.toss.commission;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindCommissionCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.CommissionResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Market;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossCommissionAdapterTest {
	@InjectMocks
	private TossCommissionAdapter tossCommissionAdapter;

	@Mock
	private TossCommissionClient tossCommissionClient;

	@Mock
	private TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 인증 토큰으로 토스증권 매매 수수료를 조회하고 애플리케이션 결과를 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권의 시장별 매매 수수료를 반환한다")
	void 토스증권의_시장별_매매_수수료를_반환한다() {
		/* given */
		FindCommissionCommand command = new FindCommissionCommand(Broker.TOSS, 1);
		AuthTokenResult authToken = new AuthTokenResult(
			Broker.TOSS,
			"access-token",
			"Bearer",
			LocalDateTime.now().plusHours(1)
		);
		TossCommissionResponse response = mock(TossCommissionResponse.class);
		TossCommissionRequest request = new TossCommissionRequest(authToken.accessToken(), 1);
		CommissionResult expected = new CommissionResult(Broker.TOSS, List.of(
			new CommissionResult.Commission(
				Market.KR, new BigDecimal("0.00015"), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31))
		));
		when(tossBrokerAuthTokenProvider.provider()).thenReturn(authToken);
		when(tossCommissionClient.findCommission(request)).thenReturn(response);
		when(response.toResult()).thenReturn(expected);

		/* when */
		CommissionResult actual = tossCommissionAdapter.findCommission(command);

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(tossBrokerAuthTokenProvider).provider();
		verify(tossCommissionClient).findCommission(request);
		verify(response).toResult();
	}
}
