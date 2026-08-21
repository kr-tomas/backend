package kr.ai.tomas.notification.application.port.out;

import kr.ai.tomas.notification.application.command.RecordEmailDeliveryCommand;

/** 이메일 발송 이력 저장소를 추상화하는 Out Port입니다. */
public interface EmailDeliveryHistoryPort {
	/** 원거래 ID를 기준으로 최종 발송 이력을 저장하거나 갱신합니다. */
	void save(RecordEmailDeliveryCommand command);
}
