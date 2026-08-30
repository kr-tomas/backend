package kr.ai.tomas.trading.adapter.in.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.event.BrokerCredentialRegisteredEvent;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import kr.ai.tomas.trading.domain.type.Broker;

class SyncBrokerAccountsEventListenerTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");

	@Test
	void 커밋_후_계좌동기화는_새_트랜잭션에서_실행한다() throws NoSuchMethodException {
		final Method sync = SyncBrokerAccountsEventListener.class
			.getDeclaredMethod("sync", BrokerCredentialRegisteredEvent.class);

		assertThat(sync.getAnnotation(Transactional.class).propagation()).isEqualTo(Propagation.REQUIRES_NEW);
	}

	@Test
	void 증권사_키를_등록하면_토스계좌를_저장한다() {
		final FindAccountsUseCase findAccountsUseCase = mock(FindAccountsUseCase.class);
		final FindBalanceUseCase findBalanceUseCase = mock(FindBalanceUseCase.class);
		final ManageAccountUseCase manageAccountUseCase = mock(ManageAccountUseCase.class);
		when(findAccountsUseCase.findAccounts(any())).thenReturn(new BrokerAccountsResult(Broker.TOSS, List.of(
			new BrokerAccountsResult.BrokerAccount("1234567890", 1),
			new BrokerAccountsResult.BrokerAccount("0987654321", 2))));
		when(findBalanceUseCase.findBalance(any())).thenReturn(
			new BalanceResult(Broker.TOSS, kr.ai.tomas.common.currency.Currency.KRW, BigDecimal.valueOf(1_000_000)));
		final var listener = new SyncBrokerAccountsEventListener(
			findAccountsUseCase, findBalanceUseCase, manageAccountUseCase);

		listener.sync(new BrokerCredentialRegisteredEvent(CUSTOMER_ID, "TOSS"));

		verify(manageAccountUseCase, times(2)).registerTossBrokerage(any());
		verify(manageAccountUseCase).registerTossBrokerage(argThat(command ->
			command.customerId().equals(CUSTOMER_ID)
				&& command.accountNumber().equals("1234567890")
				&& command.accountSequence() == 1
				&& command.accountName().equals("Toss 계좌 1")
				&& command.registeredAmount().compareTo(BigDecimal.valueOf(1_000_000)) == 0));
		verify(findAccountsUseCase).findAccounts(argThat(command -> command.broker() == Broker.TOSS));
		verify(findBalanceUseCase, times(2)).findBalance(argThat(command ->
			command.broker() == Broker.TOSS
				&& command.currency() == kr.ai.tomas.common.currency.Currency.KRW));
	}
}
