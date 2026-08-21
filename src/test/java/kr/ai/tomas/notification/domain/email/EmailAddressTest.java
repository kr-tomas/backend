package kr.ai.tomas.notification.domain.email;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.notification.domain.email.exception.EmailException;

class EmailAddressTest {
	@Test
	void 이메일_주소의_앞뒤_공백을_제거한다() {
		assertThat(new EmailAddress(" user@example.com ").value()).isEqualTo("user@example.com");
	}

	@Test
	void 이메일_주소가_없거나_형식이_잘못되면_예외가_발생한다() {
		assertThatThrownBy(() -> new EmailAddress(null))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00005");
		assertThatThrownBy(() -> new EmailAddress(" "))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00005");
		assertThatThrownBy(() -> new EmailAddress("invalid-address"))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00001");
		assertThatThrownBy(() -> new EmailAddress("a".repeat(245) + "@example.com"))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00001");
	}
}
