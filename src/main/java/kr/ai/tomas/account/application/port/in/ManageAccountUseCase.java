package kr.ai.tomas.account.application.port.in;

import java.util.UUID;

import kr.ai.tomas.account.application.command.ManageAccountCommand;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 변경합니다. */
public interface ManageAccountUseCase {
	UUID registerBrokerage(ManageAccountCommand.RegisterBrokerage command);

	UUID registerTossBrokerage(ManageAccountCommand.RegisterTossBrokerage command);

	UUID registerVirtual(ManageAccountCommand.RegisterVirtual command);

	void saveHolding(ManageAccountCommand.SaveHolding command);

	void recordTransaction(ManageAccountCommand.RecordTransaction command);
}
