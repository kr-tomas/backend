package kr.ai.tomas.customer.adapter.in.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customers")
@Adapter(type = AdapterType.IN)
public class CustomerController {
	private final FindCustomerUseCase findCustomerUseCase;

	/**
	 * 고객의 등록 정보, 증권사 등록 현황, 정기 작업 구독 현황을 조회합니다.
	 *
	 * @param customerId 조회할 고객 ID
	 * @return 고객 조회 API 응답
	 */
	@GetMapping("/{customerId}")
	public ResponseEntity<CustomerResponse> findCustomer(@PathVariable final String customerId) {
		return ResponseEntity.ok(CustomerResponse.from(
			findCustomerUseCase.findCustomer(ObjectId.of(customerId))));
	}
}
