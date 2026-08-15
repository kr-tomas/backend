package kr.ai.tomas.customer.application.port.in;

import java.util.UUID;

import kr.ai.tomas.customer.application.command.ManageCustomerCommand;

/** 고객 등록 정보와 정기 작업 구독을 관리합니다. */
public interface ManageCustomerUseCase {
	UUID registerCustomer(ManageCustomerCommand.RegisterCustomer command);

	void registerBroker(ManageCustomerCommand.RegisterBroker command);

	void changeScheduledJobSubscription(ManageCustomerCommand.ChangeScheduledJobSubscription command);
}
