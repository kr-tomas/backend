package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.port.out.BrokerBalancePort;
import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class FindBalanceServiceTest {
	@InjectMocks
	private FindBalanceService findBalanceService;

	@Mock
	private BrokerBalancePort brokerBalancePort;

	/**
	 * 잔액 조회 요청을 외부 포트에 위임하고 그 결과를 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("잔액 조회 결과를 반환한다")
	void 잔액_조회_결과를_반환한다() {
		/* given */
		FindBalanceCommand command = new FindBalanceCommand(Broker.TOSS, 1, Currency.KRW);
		BalanceResult expected = new BalanceResult(Broker.TOSS, Currency.KRW, new BigDecimal("150000.00"));
		when(brokerBalancePort.findBalance(command)).thenReturn(expected);
		log.info("잔액 조회 서비스를 테스트합니다. broker={}, currency={}", command.broker(), command.currency());

		/* when */
		BalanceResult actual = findBalanceService.findBalance(command);
		log.info("잔액 조회 서비스 결과입니다. currency={}, cashBuyingPower={}",
			actual.currency(), actual.cashBuyingPower());

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(brokerBalancePort).findBalance(command);
	}
}
