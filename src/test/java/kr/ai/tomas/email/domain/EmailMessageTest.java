package kr.ai.tomas.email.domain;

import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.email.domain.exception.EmailException;

class EmailMessageTest {
	@Test
	void 첨부파일이_없으면_빈_목록으로_생성한다() {
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("리포트")
			.body("리포트를 전달합니다.")
			.build();

		assertThat(message.attachments()).isEmpty();
		assertThat(message.recipients()).hasSize(1);
	}

	@Test
	void 필수_메시지_정보가_없으면_예외가_발생한다() {
		assertThatThrownBy(() -> new EmailMessage(null, "제목", "본문", List.of()))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailMessage(List.of(), "제목", "본문", List.of()))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailMessage(
			List.of(new EmailAddress("user@example.com")), "", "본문", List.of()))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailMessage(
			List.of(new EmailAddress("user@example.com")), "제목", "", List.of()))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "EMAL00002");
	}
}
