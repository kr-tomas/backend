package kr.ai.tomas.infrastructure.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.shell.jline.JLineInputProvider;
import org.springframework.shell.jline.PromptProvider;
import org.springframework.shell.core.command.Command;
import org.springframework.shell.core.command.CommandContext;

import java.util.function.Consumer;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;

import tools.jackson.databind.ObjectMapper;

import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.shell.ShellCommandErrorAspect;
import kr.ai.tomas.common.shell.ShellCustomerContext;
import kr.ai.tomas.common.shell.ShellErrorPresenter;
import kr.ai.tomas.common.shell.ShellBottomBar;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;

@Configuration
@NonProductionProfile
public class ShellConfig {
	@Bean
	PromptProvider promptProvider(final ShellBottomBar bottomBar) {
		return () -> {
			bottomBar.refresh();
			return new AttributedStringBuilder()
				.style(AttributedStyle.DEFAULT.bold().foreground(AttributedStyle.CYAN))
				.append("tomas")
				.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN))
				.append(" ❯ ")
				.toAttributedString();
		};
	}

	@Bean
	LineReader setupLineReader(final Terminal terminal) {
		return LineReaderBuilder.builder().terminal(terminal).build();
	}

	@Bean
	@Primary
	JLineInputProvider shellInputProvider(final LineReader lineReader, final PromptProvider promptProvider) {
		final JLineInputProvider inputProvider = new DetachingJLineInputProvider(lineReader);
		inputProvider.setPromptProvider(promptProvider);
		return inputProvider;
	}

	@Bean
	ShellCustomerContext shellCustomerContext() {
		return new ShellCustomerContext();
	}

	@Bean(destroyMethod = "close")
	ShellBottomBar shellBottomBar(final Terminal terminal, final ShellCustomerContext shellCustomerContext) {
		return new ShellBottomBar(terminal, shellCustomerContext);
	}

	@Bean
	Command shellClearCommand(final ShellBottomBar bottomBar) {
		return Command.builder()
			.name("clear")
			.description("Clear the terminal screen")
			.group("Built-In Commands")
			.execute((Consumer<CommandContext>) context -> bottomBar.clear());
	}

	@Bean
	@ConditionalOnProperty(name = "tomas.shell.setup.enabled", havingValue = "true", matchIfMissing = true)
	ShellSetupRunner shellSetupRunner(
		final FindCustomerConfigurationUseCase findConfigurationUseCase,
		final ManageCustomerUseCase manageCustomerUseCase,
		final ShellCustomerContext shellCustomerContext,
		final LineReader setupLineReader,
		final Terminal terminal
	) {
		return new ShellSetupRunner(findConfigurationUseCase, manageCustomerUseCase, shellCustomerContext,
			setupLineReader, terminal);
	}

	@Bean
	ShellOutput shellOutput(final ObjectMapper objectMapper, final Terminal terminal) {
		return new ShellOutput(objectMapper, terminal);
	}

	@Bean
	ShellErrorPresenter shellErrorPresenter(final Terminal terminal) {
		return new ShellErrorPresenter(terminal);
	}

	@Bean
	ShellCommandErrorAspect shellCommandErrorAspect(final ShellErrorPresenter shellErrorPresenter) {
		return new ShellCommandErrorAspect(shellErrorPresenter);
	}
}
