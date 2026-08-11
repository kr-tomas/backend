package kr.ai.tomas.email.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.email.application.command.SendEmailCommand;
import kr.ai.tomas.email.application.port.in.SendEmailUseCase;
import kr.ai.tomas.email.application.port.out.SendEmailPort;
import kr.ai.tomas.email.domain.EmailDeliveryResult;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class SendEmailService implements SendEmailUseCase {
	private final SendEmailPort sendEmailPort;

	@Override
	public EmailDeliveryResult send(final SendEmailCommand command) {
		return sendEmailPort.send(command.message());
	}
}
