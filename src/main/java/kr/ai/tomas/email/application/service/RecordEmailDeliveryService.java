package kr.ai.tomas.email.application.service;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.email.application.command.RecordEmailDeliveryCommand;
import kr.ai.tomas.email.application.port.in.RecordEmailDeliveryUseCase;
import kr.ai.tomas.email.application.port.out.EmailDeliveryHistoryPort;
import lombok.RequiredArgsConstructor;

/** 이메일 발송 이력을 별도 트랜잭션으로 저장하는 Application Service입니다. */
@UseCase
@RequiredArgsConstructor
public class RecordEmailDeliveryService implements RecordEmailDeliveryUseCase {
	private final EmailDeliveryHistoryPort emailDeliveryHistoryPort;

	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void record(final RecordEmailDeliveryCommand command) {
		emailDeliveryHistoryPort.save(command);
	}
}
