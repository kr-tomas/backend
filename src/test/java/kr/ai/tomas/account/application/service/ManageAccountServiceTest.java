package kr.ai.tomas.account.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.out.AccountPort;
import kr.ai.tomas.common.persistence.ObjectId;

class ManageAccountServiceTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");

	@Test
	void 등록된_실제계좌_수를_조회한다() {
		final AccountPort accountPort = mock(AccountPort.class);
		when(accountPort.countBrokerageAccounts(CUSTOMER_ID)).thenReturn(2L);

		assertThat(new ManageAccountService(accountPort).countBrokerageAccounts(CUSTOMER_ID)).isEqualTo(2L);
	}

	@Test
	void 가상계좌_수정과_제거를_저장소에_위임한다() {
		final AccountPort accountPort = mock(AccountPort.class);
		final ManageAccountService service = new ManageAccountService(accountPort);
		final ManageAccountCommand.UpdateVirtual update = ManageAccountCommand.UpdateVirtual.builder().build();
		final ManageAccountCommand.DeleteVirtual delete = ManageAccountCommand.DeleteVirtual.builder().build();

		service.updateVirtual(update);
		service.deleteVirtual(delete);

		verify(accountPort).updateVirtual(update);
		verify(accountPort).deleteVirtual(delete);
	}
}
