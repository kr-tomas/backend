package kr.ai.tomas.customer.application.service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.port.in.FindScheduledJobRecipientsUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.application.port.out.CustomerPort;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import lombok.RequiredArgsConstructor;

/** 고객 등록 정보와 정기 작업 구독을 관리합니다. */
@UseCase
@RequiredArgsConstructor
@Transactional
public class CustomerService implements
	ManageCustomerUseCase, FindScheduledJobRecipientsUseCase, FindCustomerUseCase {
	private final CustomerPort customerPort;

	@Override
	public ObjectId registerCustomer(final ManageCustomerCommand.RegisterCustomer command) {
		return customerPort.registerCustomer(command);
	}

	@Override
	public void registerBroker(final ManageCustomerCommand.RegisterBroker command) {
		customerPort.registerBroker(command);
	}

	@Override
	public void changeScheduledJobSubscription(final ManageCustomerCommand.ChangeScheduledJobSubscription command) {
		customerPort.changeScheduledJobSubscription(command);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ScheduledJobRecipientResult> findMacroeconomicReportRecipients() {
		return customerPort.findMacroeconomicReportRecipients();
	}

	@Override
	@Transactional(readOnly = true)
	public CustomerResult findCustomer(final ObjectId customerId) {
		return customerPort.findCustomer(customerId);
	}
}
