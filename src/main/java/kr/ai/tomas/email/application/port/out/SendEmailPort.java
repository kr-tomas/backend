package kr.ai.tomas.email.application.port.out;

import kr.ai.tomas.email.domain.EmailDeliveryResult;
import kr.ai.tomas.email.domain.EmailMessage;

public interface SendEmailPort {
	EmailDeliveryResult send(EmailMessage message);
}
