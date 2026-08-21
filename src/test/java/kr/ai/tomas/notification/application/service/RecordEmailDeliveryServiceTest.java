package kr.ai.tomas.notification.application.service;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import kr.ai.tomas.notification.application.command.RecordEmailDeliveryCommand;
import kr.ai.tomas.notification.application.port.out.EmailDeliveryHistoryPort;

class RecordEmailDeliveryServiceTest {
	private static final Logger log = LoggerFactory.getLogger(RecordEmailDeliveryServiceTest.class);

	@Test
	void 발송_이력_명령을_Out_Port에_전달한다() {
		final EmailDeliveryHistoryPort port = mock(EmailDeliveryHistoryPort.class);
		final RecordEmailDeliveryService service = new RecordEmailDeliveryService(port);
		final RecordEmailDeliveryCommand command = mock(RecordEmailDeliveryCommand.class);

		service.record(command);

		log.info("Email delivery history command delegated");
		verify(port).save(command);
	}
}
