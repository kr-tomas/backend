package kr.ai.tomas.common.shell;

import static org.assertj.core.api.Assertions.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.jline.terminal.Terminal;
import org.jline.terminal.impl.DumbTerminal;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.shell.core.command.annotation.Command;

import kr.ai.tomas.common.exception.GlobalException;
import kr.ai.tomas.common.exception.GlobalSystemErrorCode;

class ShellCommandErrorAspectTest {
	@Test
	void 명령이_성공하면_결과를_그대로_반환한다() {
		/* given */
		final SampleShell shell = proxy(new SampleShell());

		/* when */
		final String output = shell.success();

		/* then */
		assertThat(output).isEqualTo("OK");
	}

	@Test
	void 명령이_실패하면_명령_이름과_함께_오류_안내를_반환한다() {
		/* given */
		final SampleShell shell = proxy(new SampleShell());

		/* when */
		final String output = shell.failure();

		/* then */
		assertThat(output).contains("실행 실패", "sample failure", "GLOB00001");
	}

	@Test
	void 명령_이름이_없으면_함수_이름으로_안내한다() {
		/* given */
		final SampleShell shell = proxy(new SampleShell());

		/* when */
		final String output = shell.unnamed();

		/* then */
		assertThat(output).contains("unnamed");
	}

	private static SampleShell proxy(final SampleShell target) {
		final AspectJProxyFactory factory = new AspectJProxyFactory(target);
		factory.addAspect(new ShellCommandErrorAspect(new ShellErrorPresenter(dumbTerminal())));
		return factory.getProxy();
	}

	private static Terminal dumbTerminal() {
		try {
			return new DumbTerminal("test", "dumb", InputStream.nullInputStream(), OutputStream.nullOutputStream(),
				StandardCharsets.UTF_8);
		} catch (IOException exception) {
			throw new IllegalStateException(exception);
		}
	}

	static class SampleShell {
		@Command(name = "sample success")
		public String success() {
			return "OK";
		}

		@Command(name = "sample failure")
		public String failure() {
			throw new GlobalException(GlobalSystemErrorCode.UNEXPECTED_ERROR);
		}

		@Command
		public String unnamed() {
			throw new IllegalStateException("unnamed failure");
		}
	}
}
