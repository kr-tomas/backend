package kr.ai.tomas.email.application.command;

import kr.ai.tomas.email.domain.EmailMessage;

public record SendEmailCommand(EmailMessage message) {
}
