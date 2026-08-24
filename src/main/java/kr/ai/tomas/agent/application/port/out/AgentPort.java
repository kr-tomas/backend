package kr.ai.tomas.agent.application.port.out;

import java.util.List;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.common.persistence.ObjectId;

/** 에이전트 세션과 대화 메시지 저장소를 추상화합니다. */
public interface AgentPort {
	ObjectId createSession();

	List<ObjectId> findSessions();

	AgentMessageResult saveMessage(ManageAgentCommand.SaveMessage command);

	List<AgentMessageResult> findMessages(ObjectId sessionId);
}
