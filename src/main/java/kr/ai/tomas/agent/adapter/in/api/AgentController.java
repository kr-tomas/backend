package kr.ai.tomas.agent.adapter.in.api;

import static org.springframework.http.HttpStatus.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.in.FindAgentSessionUseCase;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/agent/sessions")
@Adapter(type = AdapterType.IN)
public class AgentController {
	private final ManageAgentUseCase manageAgentUseCase;
	private final FindAgentSessionUseCase findAgentSessionUseCase;

	/**
	 * 새로운 에이전트 대화 세션을 시작합니다.
	 *
	 * @return 생성된 세션 ID를 담은 응답
	 */
	@PostMapping
	@EventTracked(serviceCode = EventServiceCode.AGENT, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<AgentResponse.SessionCreated> startSession() {
		final ObjectId sessionId = manageAgentUseCase.startSession();
		return ResponseEntity.status(CREATED).body(new AgentResponse.SessionCreated(sessionId.value()));
	}

	/**
	 * 세션에 사용자 질의를 전달하고 에이전트 응답을 받습니다.
	 *
	 * @param sessionId 대상 세션 ID
	 * @param request 사용자 질의 내용
	 * @return 에이전트 응답 메시지
	 */
	@PostMapping("/{sessionId}/messages")
	@EventTracked(serviceCode = EventServiceCode.AGENT, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<AgentResponse.Message> sendMessage(
		@PathVariable final String sessionId,
		@RequestBody final AgentRequest.SendMessage request
	) {
		final var result = manageAgentUseCase.sendMessage(ManageAgentCommand.SendMessage.builder()
			.sessionId(ObjectId.of(sessionId))
			.content(request.content())
			.provider(LlmProvider.from(request.provider()))
			.build());
		return ResponseEntity.ok(AgentResponse.Message.from(result));
	}

	/**
	 * 세션의 대화 이력을 조회합니다.
	 *
	 * @param sessionId 조회할 세션 ID
	 * @return 세션과 대화 이력을 담은 응답
	 */
	@GetMapping("/{sessionId}")
	@EventTracked(serviceCode = EventServiceCode.AGENT, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<AgentResponse.SessionDetail> findSession(@PathVariable final String sessionId) {
		return ResponseEntity.ok(AgentResponse.SessionDetail.from(
			findAgentSessionUseCase.findSession(ObjectId.of(sessionId))));
	}
}
