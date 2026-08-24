package kr.ai.tomas.agent.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.in.FindAgentSessionUseCase;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.application.result.AgentSessionResult;
import kr.ai.tomas.agent.domain.exception.AgentErrorCode;
import kr.ai.tomas.agent.domain.exception.AgentException;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.agent.domain.type.MessageRole;
import kr.ai.tomas.common.persistence.ObjectId;

@Transactional
@Import(StubLlmPortTestConfig.class)
@SpringBootTest(properties = {
	"database.encryption-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
	"agent.llm.test-stub=true"
})
class AgentPersistenceIntegrationTest {
	private static final ObjectId UNKNOWN_SESSION_ID =
		ObjectId.of("AGNT-SESS-20260813000000-aaaaaaaaaaa");

	@Autowired
	ManageAgentUseCase manageAgentUseCase;
	@Autowired
	FindAgentSessionUseCase findAgentSessionUseCase;
	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM AGNT.agent_message");
		jdbcTemplate.update("DELETE FROM AGNT.agent_session");
	}

	@Test
	void 세션을_시작하면_새로운_세션_ID를_발급한다() {
		final ObjectId sessionId = manageAgentUseCase.startSession();

		assertThat(sessionId.serviceCode()).isEqualTo("AGNT");
		assertThat(sessionId.categoryCode()).isEqualTo("SSCR");
		assertThat(findAgentSessionUseCase.findSessions()).containsExactly(sessionId);
	}

	@Test
	void 메시지를_전송하면_사용자_메시지와_에이전트_응답이_대화_이력에_쌓인다() {
		final ObjectId sessionId = manageAgentUseCase.startSession();

		final AgentMessageResult reply = manageAgentUseCase.sendMessage(
			ManageAgentCommand.SendMessage.builder()
				.sessionId(sessionId)
				.content("안녕")
				.provider(LlmProvider.CHATGPT)
				.build());

		assertThat(reply.role()).isEqualTo(MessageRole.ASSISTANT);
		assertThat(reply.createdAt()).isNotNull();

		final AgentSessionResult session = findAgentSessionUseCase.findSession(sessionId);
		assertThat(session.messages())
			.extracting(AgentMessageResult::role)
			.containsExactly(MessageRole.USER, MessageRole.ASSISTANT);
	}

	@Test
	void 이전_대화_이후_메시지를_보내면_이력이_누적된다() {
		final ObjectId sessionId = manageAgentUseCase.startSession();
		sendMessage(sessionId, "첫번째 질문");

		sendMessage(sessionId, "두번째 질문");

		final AgentSessionResult session = findAgentSessionUseCase.findSession(sessionId);
		assertThat(session.messages()).hasSize(4);
	}

	@Test
	void 존재하지_않는_세션에_메시지를_보내면_예외가_발생한다() {
		assertThatThrownBy(() -> manageAgentUseCase.sendMessage(
			ManageAgentCommand.SendMessage.builder()
				.sessionId(UNKNOWN_SESSION_ID)
				.content("안녕")
				.provider(LlmProvider.CHATGPT)
				.build()))
			.isInstanceOf(AgentException.class)
			.extracting("code")
			.isEqualTo(AgentErrorCode.SESSION_NOT_FOUND.getCode());
	}

	@Test
	void 존재하지_않는_세션을_조회하면_예외가_발생한다() {
		assertThatThrownBy(() -> findAgentSessionUseCase.findSession(UNKNOWN_SESSION_ID))
			.isInstanceOf(AgentException.class)
			.extracting("code")
			.isEqualTo(AgentErrorCode.SESSION_NOT_FOUND.getCode());
	}

	private void sendMessage(final ObjectId sessionId, final String content) {
		manageAgentUseCase.sendMessage(ManageAgentCommand.SendMessage.builder()
			.sessionId(sessionId)
			.content(content)
			.provider(LlmProvider.CHATGPT)
			.build());
	}
}
