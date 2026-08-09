package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.port.out.BrokerAccountPort;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class FindAccountsServiceTest {
	@InjectMocks
	private FindAccountsService findAccountsService;

	@Mock
	private BrokerAccountPort brokerAccountPort;

	/**
	 * 계좌 조회 요청을 외부 포트에 위임하고 결과를 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("브로커 계좌 조회 결과를 반환한다")
	void 브로커_계좌_조회_결과를_반환한다() {
		/* given */
		FindAccountsCommand command = new FindAccountsCommand(Broker.TOSS);
		BrokerAccountsResult expected = new BrokerAccountsResult(Broker.TOSS, List.of());
		when(brokerAccountPort.findAccounts(command)).thenReturn(expected);
		log.info("계좌 조회 서비스를 테스트합니다. broker={}", command.broker());

		/* when */
		BrokerAccountsResult actual = findAccountsService.findAccounts(command);
		log.info("계좌 조회 서비스 결과입니다. accountCount={}", actual.account().size());

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(brokerAccountPort).findAccounts(command);
	}
}
