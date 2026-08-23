package kr.ai.tomas.agent.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.in.FindAgentSessionUseCase;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellOutput;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class AgentShell {
	private final ManageAgentUseCase manageAgentUseCase;
	private final FindAgentSessionUseCase findAgentSessionUseCase;
	private final ShellOutput shellOutput;

	@Command(name = "agent start", description = "에이전트 대화 세션을 시작합니다.")
	public String startSession() {
		return shellOutput.print(manageAgentUseCase.startSession());
	}

	@Command(name = "agent send", description = "에이전트 세션에 메시지를 보냅니다.")
	public String sendMessage(
		@Option(longName = "session-id", required = true) final String sessionId,
		@Option(longName = "content", required = true) final String content,
		@Option(longName = "provider", required = true) final String provider
	) {
		return shellOutput.print(manageAgentUseCase.sendMessage(ManageAgentCommand.SendMessage.builder()
			.sessionId(ObjectId.of(sessionId))
			.content(content)
			.provider(LlmProvider.from(provider))
			.build()));
	}

	@Command(name = "agent find", description = "에이전트 세션 대화 이력을 조회합니다.")
	public String findSession(
		@Option(longName = "session-id", required = true) final String sessionId
	) {
		return shellOutput.print(findAgentSessionUseCase.findSession(ObjectId.of(sessionId)));
	}
}
