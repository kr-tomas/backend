package kr.ai.tomas.notification.application.port.in;

import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;

/** 애플리케이션 내부에서 이메일 발송을 요청하기 위한 In Port입니다. */
public interface SendEmailUseCase {
	/**
	 * 이메일 발송 명령을 실행합니다.
	 *
	 * @param command 발송할 이메일 메시지를 포함한 명령
	 * @return 이메일 발송 결과
	 */
	EmailDeliveryResult send(SendEmailCommand command);
}
