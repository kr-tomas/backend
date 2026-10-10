package kr.ai.tomas.account.application.port.in;

import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.common.persistence.ObjectId;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 변경합니다. */
public interface ManageAccountUseCase {
	ObjectId registerBrokerage(ManageAccountCommand.RegisterBrokerage command);

	ObjectId registerTossBrokerage(ManageAccountCommand.RegisterTossBrokerage command);

	ObjectId registerVirtual(ManageAccountCommand.RegisterVirtual command);

	void updateVirtual(ManageAccountCommand.UpdateVirtual command);

	void deleteVirtual(ManageAccountCommand.DeleteVirtual command);

	void transfer(ManageAccountCommand.Transfer command);

	void saveHolding(ManageAccountCommand.SaveHolding command);

	void recordTransaction(ManageAccountCommand.RecordTransaction command);
}
