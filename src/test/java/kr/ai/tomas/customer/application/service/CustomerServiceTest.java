package kr.ai.tomas.customer.application.service;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.event.ReliableEventPublisher;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.out.CustomerPort;
import kr.ai.tomas.customer.event.BrokerCredentialRegisteredEvent;

class CustomerServiceTest {
	@Test
	void 증권사_인증정보를_등록하면_계좌동기화_이벤트를_발행한다() {
		final CustomerPort customerPort = mock(CustomerPort.class);
		final ReliableEventPublisher eventPublisher = mock(ReliableEventPublisher.class);
		final CustomerService service = new CustomerService(customerPort, eventPublisher);
		final ObjectId customerId = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");
		final var command = new ManageCustomerCommand.RegisterBroker(
			customerId, "TOSS", "client-id", "client-secret");

		service.registerBroker(command);

		verify(customerPort).registerBroker(command);
		verify(eventPublisher).publish(new BrokerCredentialRegisteredEvent(customerId, "TOSS"));
	}
}
