package kr.ai.tomas.account.adapter.in.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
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
@RequestMapping("/api/v1/accounts")
@Adapter(type = AdapterType.IN)
public class AccountController {
	private final FindAccountUseCase findAccountUseCase;

	/**
	 * 실제 증권사 계좌의 등록 정보, 가상 계좌, 보유 종목을 조회합니다.
	 *
	 * @param accountId 조회할 계좌 ID
	 * @return 계좌 조회 API 응답
	 */
	@GetMapping("/{accountId}")
	@EventTracked(serviceCode = EventServiceCode.ACCOUNT, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<AccountResponse> findAccount(@PathVariable final String accountId) {
		return ResponseEntity.ok(AccountResponse.from(
			findAccountUseCase.findAccount(ObjectId.of(accountId))));
	}
}
