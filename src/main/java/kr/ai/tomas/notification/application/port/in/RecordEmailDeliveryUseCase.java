package kr.ai.tomas.notification.application.port.in;

import kr.ai.tomas.notification.application.command.RecordEmailDeliveryCommand;

/** 이메일 발송 이력을 저장하는 In Port입니다. */
public interface RecordEmailDeliveryUseCase {
	/** 발송 성공 또는 실패의 최종 이력을 저장합니다. */
	void record(RecordEmailDeliveryCommand command);
}
