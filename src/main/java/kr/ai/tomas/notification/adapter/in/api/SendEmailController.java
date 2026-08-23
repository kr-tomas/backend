package kr.ai.tomas.notification.adapter.in.api;

import static org.springframework.http.HttpStatus.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.notification.application.port.in.SendEmailUseCase;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import lombok.RequiredArgsConstructor;

/** 이메일 발송 요청을 UseCase로 전달하는 HTTP In Adapter입니다. */
@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/emails")
@Adapter(type = AdapterType.IN)
public class SendEmailController {
	private final SendEmailUseCase sendEmailUseCase;

	/**
	 * 이메일을 발송하고 SMTP 전송 완료 결과를 반환합니다.
	 *
	 * @param request 이메일 발송 요청
	 * @return 이메일 발송 식별자와 완료 시각
	 */
	@PostMapping
	@EventTracked(serviceCode = EventServiceCode.NOTIFICATION, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<SendEmailResponse> send(
		@Valid @RequestBody final SendEmailRequest request
	) {
		final EmailDeliveryResult result = sendEmailUseCase.send(request.toCommand());
		return ResponseEntity.status(CREATED).body(SendEmailResponse.from(result));
	}
}
