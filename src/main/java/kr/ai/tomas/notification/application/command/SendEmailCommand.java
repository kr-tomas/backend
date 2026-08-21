package kr.ai.tomas.notification.application.command;

import static kr.ai.tomas.notification.domain.email.exception.EmailErrorCode.*;

import kr.ai.tomas.notification.domain.email.EmailMessage;
import kr.ai.tomas.notification.domain.email.exception.EmailException;

/**
 * 이메일 발송 UseCase에 전달하는 명령입니다.
 *
 * @param message 발송할 이메일 메시지
 */
public record SendEmailCommand(EmailMessage message) {
	/**
	 * 발송할 이메일 메시지가 존재하는지 검증합니다.
	 *
	 * @param message 발송할 이메일 메시지
	 * @throws EmailException 이메일 메시지가 없는 경우
	 */
	public SendEmailCommand {
		if (message == null) {
			throw new EmailException(EMAIL_MESSAGE_INVALID);
		}
	}
}
