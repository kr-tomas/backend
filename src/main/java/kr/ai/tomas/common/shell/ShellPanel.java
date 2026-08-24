package kr.ai.tomas.common.shell;

import java.util.ArrayList;
import java.util.List;

import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;

/** Shell 출력을 테두리와 색상을 가진 패널로 렌더링합니다. */
public final class ShellPanel {
	private static final AttributedStyle BORDER = AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN);
	private static final AttributedStyle TITLE = AttributedStyle.DEFAULT.bold().foreground(AttributedStyle.CYAN);
	private static final AttributedStyle REGISTERED = AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN);
	private static final AttributedStyle UNREGISTERED = AttributedStyle.DEFAULT.foreground(AttributedStyle.YELLOW);
	private static final String REGISTERED_TEXT = "등록됨";
	private static final String UNREGISTERED_TEXT = "미등록";
	private static final int MIN_WIDTH = 46;

	private final String title;
	private final List<PanelLine> lines = new ArrayList<>();
	private int labelWidth;
	private int contentWidth;

	private ShellPanel(final String title) {
		this.title = title;
	}

	/** 제목을 가진 빈 패널을 생성합니다. */
	public static ShellPanel titled(final String title) {
		return new ShellPanel(title);
	}

	/** 패널에 구분선과 함께 표시할 구획 제목을 추가합니다. */
	public ShellPanel section(final String name) {
		lines.add(new PanelLine(name, "", AttributedStyle.DEFAULT, true));
		return this;
	}

	/** 이름과 값을 한 줄로 추가합니다. */
	public ShellPanel row(final String label, final String value) {
		lines.add(new PanelLine(label, value, AttributedStyle.DEFAULT, false));
		return this;
	}

	/** 등록 여부를 색상 표시와 함께 한 줄로 추가합니다. */
	public ShellPanel status(final String label, final boolean registered) {
		lines.add(new PanelLine(label, registered ? REGISTERED_TEXT : UNREGISTERED_TEXT,
			registered ? REGISTERED : UNREGISTERED, false));
		return this;
	}

	/** 터미널이 지원하는 형식으로 패널 문자열을 만듭니다. 색상을 지원하지 않으면 자동으로 제거합니다. */
	public String render(final Terminal terminal) {
		labelWidth = longest(false, 2);
		contentWidth = Math.max(Math.max(MIN_WIDTH, labelWidth + longestValue()),
			Math.max(longest(true, 3), columns(title) + 3));
		final AttributedStringBuilder output = new AttributedStringBuilder();
		appendHeading(output, new Heading('╭', title, '╮'));
		lines.forEach(line -> appendLine(output, line));
		output.style(BORDER).append('╰').append(rule(contentWidth + 2)).append('╯');
		return output.toAttributedString().toAnsi(terminal);
	}

	private void appendLine(final AttributedStringBuilder output, final PanelLine line) {
		if (line.section()) {
			appendHeading(output, new Heading('├', line.label(), '┤'));
			return;
		}
		output.style(BORDER).append("│ ")
			.style(AttributedStyle.DEFAULT).append(line.label()).append(spaces(labelWidth - columns(line.label())))
			.style(line.style()).append(line.value())
			.append(spaces(contentWidth - labelWidth - columns(line.value())))
			.style(BORDER).append(" │\n");
	}

	private void appendHeading(final AttributedStringBuilder output, final Heading heading) {
		output.style(BORDER).append(heading.left()).append("─ ")
			.style(TITLE).append(heading.text())
			.style(BORDER).append(' ').append(rule(contentWidth - 1 - columns(heading.text())))
			.append(heading.right()).append('\n');
	}

	private int longest(final boolean section, final int extra) {
		return lines.stream().filter(line -> line.section() == section)
			.mapToInt(line -> columns(line.label()) + extra).max().orElse(0);
	}

	private int longestValue() {
		return lines.stream().filter(line -> !line.section())
			.mapToInt(line -> columns(line.value())).max().orElse(0);
	}

	private static String rule(final int count) {
		return "─".repeat(Math.max(count, 0));
	}

	private static String spaces(final int count) {
		return " ".repeat(Math.max(count, 0));
	}

	private static int columns(final String text) {
		return new AttributedString(text).columnLength();
	}

	private record PanelLine(String label, String value, AttributedStyle style, boolean section) {
	}

	private record Heading(char left, String text, char right) {
	}
}
