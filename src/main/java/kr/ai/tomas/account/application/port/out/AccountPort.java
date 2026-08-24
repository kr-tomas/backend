package kr.ai.tomas.account.application.port.out;

import java.util.List;

import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.common.persistence.ObjectId;

/** 계좌와 계좌별 자산 이력 저장소를 추상화하는 Out Port입니다. */
public interface AccountPort {
	ObjectId registerBrokerage(ManageAccountCommand.RegisterBrokerage command);

	ObjectId registerTossBrokerage(ManageAccountCommand.RegisterTossBrokerage command);

	ObjectId registerVirtual(ManageAccountCommand.RegisterVirtual command);

	void updateBrokerage(ManageAccountCommand.UpdateBrokerage command);

	void deleteBrokerage(ManageAccountCommand.DeleteBrokerage command);

	void saveHolding(ManageAccountCommand.SaveHolding command);

	void recordTransaction(ManageAccountCommand.RecordTransaction command);

	AccountResult findAccount(ObjectId accountId);

	AccountResult findAccount(ObjectId customerId, ObjectId accountId);

	List<AccountResult> findAccounts(ObjectId customerId);

	long countBrokerageAccounts(ObjectId customerId);
}
