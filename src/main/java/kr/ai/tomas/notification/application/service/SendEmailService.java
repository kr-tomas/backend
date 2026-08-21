package kr.ai.tomas.notification.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.notification.adapter.in.aop.EmailDeliveryTracked;
import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.application.port.in.SendEmailUseCase;
import kr.ai.tomas.notification.application.port.out.SendEmailPort;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import lombok.RequiredArgsConstructor;

/** 이메일 발송 명령을 외부 전송 Port에 위임하는 Application Service입니다. */
@UseCase
@RequiredArgsConstructor
public class SendEmailService implements SendEmailUseCase {
	private final SendEmailPort sendEmailPort;

	/**
	 * 이메일 명령에서 메시지를 추출하여 외부 전송 Port로 전달합니다.
	 *
	 * @param command 발송할 이메일 메시지를 포함한 명령
	 * @return 이메일 발송 결과
	 */
	@Override
	@EmailDeliveryTracked
	@EventTracked(serviceCode = EventServiceCode.NOTIFICATION, propagation = EventTracePropagation.REQUIRED)
	public EmailDeliveryResult send(final SendEmailCommand command) {
		return sendEmailPort.send(command.message());
	}
}
