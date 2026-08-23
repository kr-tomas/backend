package kr.ai.tomas.customer.adapter.in.api;

import java.util.List;

import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;

public record CustomerResponse(
	String customerId,
	String nickname,
	String emailAddress,
	List<Broker> brokers,
	List<ScheduledJob> scheduledJobs
) {
	/**
	 * 애플리케이션 고객 조회 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 고객 조회 결과
	 * @return 변환된 고객 API 응답
	 */
	public static CustomerResponse from(final CustomerResult result) {
		return new CustomerResponse(
			result.customerId().value(),
			result.nickname(),
			result.emailAddress(),
			result.brokers().stream().map(Broker::from).toList(),
			result.scheduledJobs().stream().map(ScheduledJob::from).toList()
		);
	}

	public record Broker(String brokerCode) {
		private static Broker from(final CustomerResult.Broker broker) {
			return new Broker(broker.brokerCode());
		}
	}

	public record ScheduledJob(ScheduledJobType jobType, boolean enabled) {
		private static ScheduledJob from(final CustomerResult.ScheduledJob scheduledJob) {
			return new ScheduledJob(scheduledJob.jobType(), scheduledJob.enabled());
		}
	}
}
