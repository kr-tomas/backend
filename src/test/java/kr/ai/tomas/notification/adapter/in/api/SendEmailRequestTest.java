package kr.ai.tomas.notification.adapter.in.api;

import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.notification.application.command.SendEmailCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class SendEmailRequestTest {
	/** 첨부파일을 생략한 요청을 빈 첨부파일 목록을 가진 명령으로 변환하는지 검증합니다. */
	@Test
	void 첨부파일을_생략하면_빈_목록으로_변환한다() {
		/* given */
		final SendEmailRequest request = new SendEmailRequest(
			List.of("customer@example.com"), "제목", "본문", null);
		log.info("Testing email request conversion without attachments.");

		/* when */
		final SendEmailCommand command = request.toCommand();

		/* then */
		assertThat(command.message().attachments()).isEmpty();
		assertThat(command.message().recipients()).singleElement()
			.extracting(recipient -> recipient.value())
			.isEqualTo("customer@example.com");
	}
}
