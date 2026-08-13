package kr.ai.tomas.account.application.port.in;

import kr.ai.tomas.account.application.command.ManageAccountCommand;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 변경합니다. */
public interface ManageAccountUseCase {
	void registerBrokerage(ManageAccountCommand.RegisterBrokerage command);

	void registerTossBrokerage(ManageAccountCommand.RegisterTossBrokerage command);

	void registerVirtual(ManageAccountCommand.RegisterVirtual command);

	void saveHolding(ManageAccountCommand.SaveHolding command);

	void recordTransaction(ManageAccountCommand.RecordTransaction command);
}
