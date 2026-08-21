package kr.ai.tomas.notification.application.port.out;

import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import kr.ai.tomas.notification.domain.email.EmailMessage;

/** 이메일 공급자 기술과 분리된 이메일 발송 Out Port입니다. */
public interface SendEmailPort {
	/**
	 * 외부 이메일 공급자를 통해 메시지를 전송합니다.
	 *
	 * @param message 전송할 이메일 메시지
	 * @return 외부 전송이 완료된 결과
	 */
	EmailDeliveryResult send(EmailMessage message);
}
