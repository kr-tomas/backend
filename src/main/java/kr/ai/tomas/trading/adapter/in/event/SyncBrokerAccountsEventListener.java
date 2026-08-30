package kr.ai.tomas.trading.adapter.in.event;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.customer.event.BrokerCredentialRegisteredEvent;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.RequiredArgsConstructor;

/** 증권사 인증정보 등록 후 증권사 계좌를 Account 모듈에 동기화합니다. */
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class SyncBrokerAccountsEventListener {
	private final FindAccountsUseCase findAccountsUseCase;
	private final FindBalanceUseCase findBalanceUseCase;
	private final ManageAccountUseCase manageAccountUseCase;

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void sync(final BrokerCredentialRegisteredEvent event) {
		final Broker broker = Broker.from(event.brokerCode());
		findAccountsUseCase.findAccounts(new FindAccountsCommand(broker)).account()
			.forEach(account -> manageAccountUseCase.registerTossBrokerage(
				ManageAccountCommand.RegisterTossBrokerage.builder()
					.customerId(event.customerId())
					.accountNumber(account.accountNumber())
					.accountSequence(account.accountSequence())
					.accountName("Toss 계좌 " + account.accountSequence())
					.registeredAmount(findBalanceUseCase.findBalance(
						new FindBalanceCommand(broker, account.accountSequence(), Currency.KRW)).cashBuyingPower())
					.currency(Currency.KRW)
					.build()));
	}
}
