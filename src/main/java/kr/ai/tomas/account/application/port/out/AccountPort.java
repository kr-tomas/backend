package kr.ai.tomas.account.application.port.out;

import java.util.UUID;

import kr.ai.tomas.account.application.command.ManageAccountCommand;

/** 계좌와 계좌별 자산 이력 저장소를 추상화하는 Out Port입니다. */
public interface AccountPort {
	UUID registerBrokerage(ManageAccountCommand.RegisterBrokerage command);

	UUID registerTossBrokerage(ManageAccountCommand.RegisterTossBrokerage command);

	UUID registerVirtual(ManageAccountCommand.RegisterVirtual command);

	void saveHolding(ManageAccountCommand.SaveHolding command);

	void recordTransaction(ManageAccountCommand.RecordTransaction command);
}
