package kr.ai.tomas.common.shell;

import java.util.List;

import org.jline.terminal.Terminal;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.jline.utils.InfoCmp.Capability;
import org.jline.utils.Status;

/** Shell 하단에 입력 영역과 활성 고객을 고정 표시합니다. */
public class ShellBottomBar {
	private final Terminal terminal;
	private final Status status;
	private final ShellCustomerContext customerContext;

	public ShellBottomBar(final Terminal terminal, final ShellCustomerContext customerContext) {
		this.terminal = terminal;
		this.status = supportsBottomBar(terminal) ? Status.getStatus(terminal) : null;
		this.customerContext = customerContext;
		if (status != null) {
			status.setBorder(true);
		}
	}

	public void refresh() {
		if (status == null) {
			return;
		}
		status.update(List.of(new AttributedStringBuilder()
			.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN))
			.append("현재 사용자: ")
			.style(AttributedStyle.DEFAULT.bold())
			.append(customerContext.nickname())
			.toAttributedString()));
		movePromptToBottom();
	}

	public void clear() {
		if (status != null) {
			status.reset();
		}
		if (!terminal.puts(Capability.clear_screen)) {
			terminal.writer().print("\033[H\033[2J");
		}
		refresh();
	}

	public void close() {
		if (status != null) {
			status.close();
		}
	}

	private void movePromptToBottom() {
		terminal.puts(Capability.cursor_address,
			Math.max(0, terminal.getHeight() - status.size() - 1), 0);
		terminal.flush();
	}

	private boolean supportsBottomBar(final Terminal terminal) {
		return terminal.getHeight() > 0
			&& terminal.getWidth() > 0
			&& terminal.getStringCapability(Capability.change_scroll_region) != null
			&& terminal.getStringCapability(Capability.save_cursor) != null
			&& terminal.getStringCapability(Capability.restore_cursor) != null
			&& terminal.getStringCapability(Capability.cursor_address) != null;
	}
}
