package kr.ai.tomas.account.application.service;

import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.account.application.port.out.AccountPort;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.RequiredArgsConstructor;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 저장합니다. */
@UseCase
@RequiredArgsConstructor
@Transactional
public class ManageAccountService implements ManageAccountUseCase {
	private final AccountPort accountPort;

	@Override
	public ObjectId registerBrokerage(final ManageAccountCommand.RegisterBrokerage command) {
		return accountPort.registerBrokerage(command);
	}

	@Override
	public ObjectId registerTossBrokerage(final ManageAccountCommand.RegisterTossBrokerage command) {
		return accountPort.registerTossBrokerage(command);
	}

	@Override
	public ObjectId registerVirtual(final ManageAccountCommand.RegisterVirtual command) {
		return accountPort.registerVirtual(command);
	}

	@Override
	public void saveHolding(final ManageAccountCommand.SaveHolding command) {
		accountPort.saveHolding(command);
	}

	@Override
	public void recordTransaction(final ManageAccountCommand.RecordTransaction command) {
		accountPort.recordTransaction(command);
	}
}
