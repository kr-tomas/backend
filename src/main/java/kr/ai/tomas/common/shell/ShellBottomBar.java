package kr.ai.tomas.common.shell;

import java.util.List;

import org.jline.terminal.Terminal;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.jline.utils.Status;

/** Shell 하단에 입력 영역과 활성 고객을 고정 표시합니다. */
public class ShellBottomBar {
	private final Status status;
	private final ShellCustomerContext customerContext;

	public ShellBottomBar(final Terminal terminal, final ShellCustomerContext customerContext) {
		this.status = Status.getStatus(terminal);
		this.customerContext = customerContext;
		if (status != null) {
			status.setBorder(true);
		}
	}

	public void refresh() {
		if (status == null) {
			return;
		}
		status.reset();
		status.update(List.of(new AttributedStringBuilder()
			.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN))
			.append("현재 사용자: ")
			.style(AttributedStyle.DEFAULT.bold())
			.append(customerContext.nickname())
			.toAttributedString()));
	}

	public void close() {
		if (status != null) {
			status.close();
		}
	}
}
