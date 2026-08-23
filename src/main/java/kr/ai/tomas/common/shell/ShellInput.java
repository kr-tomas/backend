package kr.ai.tomas.common.shell;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.shell.jline.tui.component.flow.ComponentFlow;
import org.springframework.shell.jline.tui.component.flow.SelectItem;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/** Spring Shell 명령 실행 후 필요한 값을 대화형으로 입력받습니다. */
@Component
@RequiredArgsConstructor
public class ShellInput {
	private static final String INPUT = "input";
	private final ObjectProvider<ComponentFlow.Builder> flowBuilderProvider;

	public String required(final String label) {
		return value(flowBuilderProvider.getObject()
			.withStringInput(INPUT).name(label).required().and().build());
	}

	public String optional(final String label) {
		return value(flowBuilderProvider.getObject()
			.withStringInput(INPUT).name(label).and().build());
	}

	public String defaulted(final String label, final String defaultValue) {
		return value(flowBuilderProvider.getObject()
			.withStringInput(INPUT).name(label).defaultValue(defaultValue).and().build());
	}

	public String secret(final String label) {
		return value(flowBuilderProvider.getObject()
			.withStringInput(INPUT).name(label).maskCharacter('*').required().and().build());
	}

	public String select(final String label, final List<SelectItem> items) {
		return value(flowBuilderProvider.getObject()
			.withSingleItemSelector(INPUT).name(label).selectItems(items).and().build());
	}

	public String select(final String label, final String... values) {
		return select(label, java.util.Arrays.stream(values).map(value -> SelectItem.of(value, value)).toList());
	}

	private String value(final ComponentFlow flow) {
		return flow.run().getContext().get(INPUT, String.class);
	}
}
