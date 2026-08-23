package kr.ai.tomas.agent.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;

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
		return shellOutput.print(manageAgentUseCase.sendMessage(ManageAgentCommand.SendMessage.builder()
			.sessionId(ObjectId.of(shellInput.required("세션 ObjectId")))
			.content(shellInput.required("메시지"))
			.provider(LlmProvider.from(shellInput.select("LLM", "CHATGPT", "CLAUDE", "GEMINI")))
			.build()));
	}

	@Command(name = "agent find", description = "에이전트 세션 대화 이력을 조회합니다.")
	public String findSession() {
		return shellOutput.print(findAgentSessionUseCase.findSession(
			ObjectId.of(shellInput.required("세션 ObjectId"))));
	}
}
