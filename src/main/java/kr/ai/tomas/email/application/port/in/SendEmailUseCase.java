package kr.ai.tomas.email.application.port.in;

import kr.ai.tomas.email.application.command.SendEmailCommand;
import kr.ai.tomas.email.domain.EmailDeliveryResult;

public interface SendEmailUseCase {
	EmailDeliveryResult send(SendEmailCommand command);
}
