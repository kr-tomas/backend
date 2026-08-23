package kr.ai.tomas.trading.adapter.in.event;

import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.event.BrokerCredentialRegisteredEvent;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import kr.ai.tomas.trading.domain.type.Broker;

class SyncBrokerAccountsEventListenerTest {
	@Test
	void 증권사_키를_등록하면_토스계좌를_저장한다() {
		final FindAccountsUseCase findAccountsUseCase = mock(FindAccountsUseCase.class);
		final ManageAccountUseCase manageAccountUseCase = mock(ManageAccountUseCase.class);
		when(findAccountsUseCase.findAccounts(any())).thenReturn(new BrokerAccountsResult(Broker.TOSS, List.of(
			new BrokerAccountsResult.BrokerAccount("1234567890", 1),
			new BrokerAccountsResult.BrokerAccount("0987654321", 2))));
		final var listener = new SyncBrokerAccountsEventListener(findAccountsUseCase, manageAccountUseCase);

		listener.sync(new BrokerCredentialRegisteredEvent(
			ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa"), "TOSS"));

		verify(manageAccountUseCase, times(2)).registerTossBrokerage(any());
		verify(manageAccountUseCase).registerTossBrokerage(argThat(command ->
			command.accountNumber().equals("1234567890")
				&& command.accountSequence() == 1
				&& command.accountName().equals("Toss 계좌 1")
				&& command.registeredAmount().signum() == 0));
		verify(findAccountsUseCase).findAccounts(argThat(command -> command.broker() == Broker.TOSS));
	}
}
