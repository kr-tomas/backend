package kr.ai.tomas.infrastructure.config;

import java.io.IOException;
import java.util.function.Supplier;

import org.jline.reader.LineReader;
import org.springframework.shell.jline.JLineInputProvider;

/** {@code exit} 입력 시 애플리케이션을 종료하지 않고 현재 screen 연결만 분리합니다. */
public class DetachingJLineInputProvider extends JLineInputProvider {
	private final Supplier<ProcessBuilder> processBuilderSupplier;

	public DetachingJLineInputProvider(final LineReader lineReader) {
		this(lineReader, () -> new ProcessBuilder("screen", "-S", System.getenv("STY"), "-X", "detach"));
	}

	DetachingJLineInputProvider(
		final LineReader lineReader,
		final Supplier<ProcessBuilder> processBuilderSupplier
	) {
		super(lineReader);
		this.processBuilderSupplier = processBuilderSupplier;
	}

	@Override
	public String readInput() {
		final String input = super.readInput();
		if (!input.equalsIgnoreCase("exit")) {
			return input;
		}
		detachScreen();
		return "";
	}

	private void detachScreen() {
		try {
			processBuilderSupplier.get().start();
		} catch (IOException exception) {
			throw new IllegalStateException("Shell 연결을 종료하지 못했습니다.", exception);
		}
	}
}
