package kr.ai.tomas.trading.adapter.in.api.account;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/account")
@Adapter(type = AdapterType.IN)
public class BrokerAccountController {
	private final FindAccountsUseCase findAccountsUseCase;

	/**
	 * 브로커에서 사용 가능한 계좌 목록을 조회합니다.
	 *
	 * @param broker 조회할 브로커
	 * @return 브로커와 계좌 목록
	 */
	@GetMapping
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<AccountsResponse> findAccounts(@RequestParam final String broker) {
		FindAccountsCommand command = new FindAccountsCommand(Broker.from(broker));
		BrokerAccountsResult result = findAccountsUseCase.findAccounts(command);
		return ResponseEntity.ok(AccountsResponse.from(result));
	}
}
