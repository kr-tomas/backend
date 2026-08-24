package kr.ai.tomas.common.shell;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.jline.terminal.Terminal;
import org.jline.terminal.impl.AbstractTerminal;
import org.jline.utils.Status;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.persistence.ObjectId;

class ShellBottomBarTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260824000000-aaaaaaaaaaa");

	@Test
	void 하단에_현재_사용자명을_표시한다() {
		final AbstractTerminal terminal = mock(AbstractTerminal.class);
		final Status status = mock(Status.class);
		when(terminal.getStatus(true)).thenReturn(status);
		final ShellCustomerContext context = new ShellCustomerContext();
		context.use(CUSTOMER_ID, "토마스");

		new ShellBottomBar(terminal, context).refresh();

		verify(status).setBorder(true);
		verify(status).reset();
		verify(status).update(argThat(lines -> lines.size() == 1
			&& lines.getFirst().toString().contains("현재 사용자: 토마스")));
	}

	@Test
	void 상태영역을_지원하지_않아도_오류없이_동작한다() {
		final Terminal terminal = mock(Terminal.class);

		assertThatCode(() -> {
			final ShellBottomBar bottomBar = new ShellBottomBar(terminal, new ShellCustomerContext());
			bottomBar.refresh();
			bottomBar.close();
		}).doesNotThrowAnyException();
	}
}
