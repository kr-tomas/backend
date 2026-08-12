package kr.ai.tomas.email.application.command;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.email.domain.exception.EmailException;

class SendEmailCommandTest {
	@Test
	void 이메일_메시지가_없으면_명령을_생성할_수_없다() {
		assertThatThrownBy(() -> new SendEmailCommand(null))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "EMAL00002");
	}
}
