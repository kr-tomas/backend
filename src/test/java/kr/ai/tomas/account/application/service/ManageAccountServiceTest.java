package kr.ai.tomas.account.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.account.application.port.out.AccountPort;

class ManageAccountServiceTest {
	@Test
	void 등록된_실제계좌_수를_조회한다() {
		final AccountPort accountPort = mock(AccountPort.class);
		when(accountPort.countBrokerageAccounts()).thenReturn(2L);

		assertThat(new ManageAccountService(accountPort).countBrokerageAccounts()).isEqualTo(2L);
	}
}
