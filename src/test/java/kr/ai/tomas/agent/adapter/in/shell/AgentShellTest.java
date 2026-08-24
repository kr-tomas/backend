package kr.ai.tomas.agent.adapter.in.shell;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.agent.application.port.in.FindAgentSessionUseCase;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.application.result.AgentSessionResult;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;

class AgentShellTest {
	private static final ObjectId SESSION_ID = ObjectId.of("AGNT-SSCR-20260823000000-aaaaaaaaaaa");
	private final ManageAgentUseCase manageAgentUseCase = mock(ManageAgentUseCase.class);
	private final FindAgentSessionUseCase findAgentSessionUseCase = mock(FindAgentSessionUseCase.class);
	private final ShellInput shellInput = mock(ShellInput.class);
	private final ShellOutput shellOutput = mock(ShellOutput.class);
	private final AgentShell agentShell =
		new AgentShell(manageAgentUseCase, findAgentSessionUseCase, shellInput, shellOutput);

	@Test
	void 에이전트_세션을_선택해_조회한다() {
		final AgentSessionResult session = new AgentSessionResult(SESSION_ID, List.of());
		when(findAgentSessionUseCase.findSessions()).thenReturn(List.of(SESSION_ID));
		when(shellInput.select(eq("에이전트 세션"), anyList())).thenReturn(SESSION_ID.value());
		when(findAgentSessionUseCase.findSession(SESSION_ID)).thenReturn(session);
		when(shellOutput.print(session)).thenReturn("session");
		final ArgumentCaptor<List<SelectItem>> items = ArgumentCaptor.forClass(List.class);

		assertThat(agentShell.findSession()).isEqualTo("session");

		verify(shellInput).select(eq("에이전트 세션"), items.capture());
		assertThat(items.getValue()).extracting(SelectItem::name).containsExactly("1. " + SESSION_ID.value());
	}

	@Test
	void 에이전트_세션이_없으면_메시지를_보내지_않는다() {
		when(findAgentSessionUseCase.findSessions()).thenReturn(List.of());
		when(shellOutput.print("에이전트 세션이 없습니다. agent start를 먼저 실행하세요.")).thenReturn("empty");

		assertThat(agentShell.sendMessage()).isEqualTo("empty");
		verifyNoInteractions(shellInput, manageAgentUseCase);
	}
}
