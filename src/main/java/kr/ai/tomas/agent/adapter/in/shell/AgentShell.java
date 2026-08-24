package kr.ai.tomas.agent.adapter.in.shell;

import java.util.List;
import java.util.stream.IntStream;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.in.FindAgentSessionUseCase;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class AgentShell {
	private final ManageAgentUseCase manageAgentUseCase;
	private final FindAgentSessionUseCase findAgentSessionUseCase;
	private final ShellInput shellInput;
	private final ShellOutput shellOutput;

	@Command(name = "agent start", description = "에이전트 대화 세션을 시작합니다.")
	public String startSession() {
		return shellOutput.print(manageAgentUseCase.startSession());
	}

	@Command(name = "agent send", description = "에이전트 세션에 메시지를 보냅니다.")
	public String sendMessage() {
		final List<ObjectId> sessionIds = findAgentSessionUseCase.findSessions();
		if (sessionIds.isEmpty()) {
			return shellOutput.print("에이전트 세션이 없습니다. agent start를 먼저 실행하세요.");
		}
		return shellOutput.print(manageAgentUseCase.sendMessage(ManageAgentCommand.SendMessage.builder()
			.sessionId(sessionId(sessionIds))
			.content(shellInput.required("메시지"))
			.provider(LlmProvider.from(shellInput.select("LLM", "CHATGPT", "CLAUDE", "GEMINI")))
			.build()));
	}

	@Command(name = "agent find", description = "에이전트 세션 대화 이력을 조회합니다.")
	public String findSession() {
		final List<ObjectId> sessionIds = findAgentSessionUseCase.findSessions();
		if (sessionIds.isEmpty()) {
			return shellOutput.print("에이전트 세션이 없습니다. agent start를 먼저 실행하세요.");
		}
		return shellOutput.print(findAgentSessionUseCase.findSession(sessionId(sessionIds)));
	}

	private ObjectId sessionId(final List<ObjectId> sessionIds) {
		return ObjectId.of(shellInput.select("에이전트 세션", IntStream.range(0, sessionIds.size())
			.mapToObj(index -> SelectItem.of((index + 1) + ". " + sessionIds.get(index).value(),
				sessionIds.get(index).value()))
			.toList()));
	}
}
