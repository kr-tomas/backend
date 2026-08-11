package kr.ai.tomas.email.application.command;

import kr.ai.tomas.email.domain.EmailMessage;

/**
 * 이메일 발송 UseCase에 전달하는 명령입니다.
 *
 * @param message 발송할 이메일 메시지
 */
public record SendEmailCommand(EmailMessage message) {
}
