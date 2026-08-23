package kr.ai.tomas.customer.adapter.in.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customers")
@Adapter(type = AdapterType.IN)
public class CustomerController {
	private final FindCustomerUseCase findCustomerUseCase;
	private final ManageCustomerUseCase manageCustomerUseCase;

	/**
	 * 고객의 등록 정보, 증권사 등록 현황, 정기 작업 구독 현황을 조회합니다.
	 *
	 * @param customerId 조회할 고객 ID
	 * @return 고객 조회 API 응답
	 */
	@GetMapping("/{customerId}")
	@EventTracked(serviceCode = EventServiceCode.CUSTOMER, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<CustomerResponse> findCustomer(@PathVariable final String customerId) {
		return ResponseEntity.ok(CustomerResponse.from(
			findCustomerUseCase.findCustomer(ObjectId.of(customerId))));
	}

	/**
	 * 고객의 증권사 인증정보를 등록하거나 교체합니다.
	 *
	 * @param customerId 대상 고객 ID
	 * @param request 증권사 코드와 인증정보
	 * @return 응답 본문 없는 성공 응답
	 */
	@PutMapping("/{customerId}/brokers")
	@EventTracked(serviceCode = EventServiceCode.CUSTOMER, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<Void> registerBroker(
		@PathVariable final String customerId,
		@RequestBody final CustomerRequest.RegisterBroker request
	) {
		manageCustomerUseCase.registerBroker(ManageCustomerCommand.RegisterBroker.builder()
			.customerId(ObjectId.of(customerId))
			.brokerCode(request.brokerCode())
			.clientId(request.clientId())
			.clientSecret(request.clientSecret())
			.build());
		return ResponseEntity.noContent().build();
	}

	/**
	 * 고객의 정기 작업 구독 여부를 변경합니다.
	 *
	 * @param customerId 대상 고객 ID
	 * @param jobType 변경할 정기 작업 종류
	 * @param request 변경할 구독 여부
	 * @return 응답 본문 없는 성공 응답
	 */
	@PatchMapping("/{customerId}/scheduled-jobs/{jobType}")
	@EventTracked(serviceCode = EventServiceCode.CUSTOMER, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<Void> changeScheduledJobSubscription(
		@PathVariable final String customerId,
		@PathVariable final ScheduledJobType jobType,
		@RequestBody final CustomerRequest.ChangeScheduledJobSubscription request
	) {
		manageCustomerUseCase.changeScheduledJobSubscription(
			ManageCustomerCommand.ChangeScheduledJobSubscription.builder()
				.customerId(ObjectId.of(customerId))
				.jobType(jobType)
				.enabled(request.enabled())
				.build());
		return ResponseEntity.noContent().build();
	}
}
