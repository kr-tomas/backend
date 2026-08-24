package kr.ai.tomas.customer.application.port.in;

import java.util.List;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.result.CustomerResult;

/** 고객의 등록 정보를 조회합니다. */
public interface FindCustomerUseCase {
	CustomerResult findCustomer(ObjectId customerId);

	List<CustomerResult> findCustomers();
}
