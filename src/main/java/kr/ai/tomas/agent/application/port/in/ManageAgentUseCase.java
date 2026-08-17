package kr.ai.tomas.agent.application.port.in;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.common.persistence.ObjectId;

/** 에이전트 세션을 시작하고 질의를 전달합니다. */
public interface ManageAgentUseCase {
	ObjectId startSession();

	AgentMessageResult sendMessage(ManageAgentCommand.SendMessage command);
}
