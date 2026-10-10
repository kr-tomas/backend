package kr.ai.tomas.common.shell;

import static org.assertj.core.api.Assertions.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.jline.reader.EndOfFileException;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.impl.DumbTerminal;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.web.client.ResourceAccessException;

import kr.ai.tomas.common.exception.GlobalException;
import kr.ai.tomas.common.exception.GlobalSystemErrorCode;

class ShellErrorPresenterTest {
	private final ShellErrorPresenter shellErrorPresenter = new ShellErrorPresenter(dumbTerminal());

	@Test
	void 프로젝트_예외가_발생하면_해당_오류_코드와_메시지를_출력한다() {
		/* given */
		final GlobalException exception = new GlobalException(GlobalSystemErrorCode.UNEXPECTED_ERROR);

		/* when */
		final String output = shellErrorPresenter.print("exchange rate", exception);

		/* then */
		assertThat(output).contains("실행 실패", "exchange rate", "GLOB00001",
			GlobalSystemErrorCode.UNEXPECTED_ERROR.getMessage(), "`status`");
	}

	@Test
	void 입력을_취소하면_취소_오류_코드를_출력한다() {
		/* when */
		final String output = shellErrorPresenter.print("account find", new UserInterruptException("^C"));

		/* then */
		assertThat(output).contains("SHEL00001", ShellErrorCode.INPUT_CANCELLED.getMessage(), "다시 실행");
	}

	@Test
	void 입력이_종료되면_입력_종료_오류_코드를_출력한다() {
		/* when */
		final String output = shellErrorPresenter.print("account find", new EndOfFileException());

		/* then */
		assertThat(output).contains("SHEL00002", ShellErrorCode.INPUT_CLOSED.getMessage());
	}

	@Test
	void 잘못된_입력이면_입력_값_확인을_안내한다() {
		/* when */
		final String output = shellErrorPresenter.print("exchange rate", new NumberFormatException("abc"));

		/* then */
		assertThat(output).contains("SHEL00003", ShellErrorCode.INVALID_INPUT.getMessage(), "입력 값을 확인");
	}

	@Test
	void 외부_API_호출에_실패하면_재시도를_안내한다() {
		/* when */
		final String output = shellErrorPresenter.print("trading prices", new ResourceAccessException("timeout"));

		/* then */
		assertThat(output).contains("SHEL00004", ShellErrorCode.EXTERNAL_API_FAILED.getMessage(), "잠시 후 다시 실행");
	}

	@Test
	void 파일_입출력에_실패하면_외부_연동_오류_코드를_출력한다() {
		/* when */
		final String output = shellErrorPresenter.print("email send", new IOException("broken pipe"));

		/* then */
		assertThat(output).contains("SHEL00004", ShellErrorCode.EXTERNAL_API_FAILED.getMessage());
	}

	@Test
	void 데이터베이스_처리에_실패하면_저장소_오류_코드를_출력한다() {
		/* when */
		final String output = shellErrorPresenter.print("customer find",
			new DataAccessResourceFailureException("connection refused"));

		/* then */
		assertThat(output).contains("SHEL00005", ShellErrorCode.DATABASE_FAILED.getMessage());
	}

	@Test
	void 원인_예외에_분류_가능한_예외가_있으면_그_분류로_출력한다() {
		/* given */
		final Exception exception = new IllegalStateException("wrapper",
			new GlobalException(GlobalSystemErrorCode.UNEXPECTED_ERROR));

		/* when */
		final String output = shellErrorPresenter.print("report portfolio", exception);

		/* then */
		assertThat(output).contains("GLOB00001", "`status`");
	}

	@Test
	void 알_수_없는_예외이면_스택_트레이스와_예외_메시지를_출력하지_않는다() {
		/* given */
		final Exception exception = new IllegalStateException("apiKey=SECRET-TOKEN-1234, account=12345678901");

		/* when */
		final String output = shellErrorPresenter.print("customer broker-register", exception);

		/* then */
		assertThat(output).contains("GLOB00001", GlobalSystemErrorCode.UNEXPECTED_ERROR.getMessage(), "DEBUG 로그");
		assertThat(output).doesNotContain("SECRET-TOKEN-1234", "12345678901", "IllegalStateException",
			"kr.ai.tomas", "\tat ");
	}

	private static Terminal dumbTerminal() {
		try {
			return new DumbTerminal("test", "dumb", InputStream.nullInputStream(), OutputStream.nullOutputStream(),
				StandardCharsets.UTF_8);
		} catch (IOException exception) {
			throw new IllegalStateException(exception);
		}
	}
}
