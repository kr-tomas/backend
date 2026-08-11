package kr.ai.tomas.email.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 이메일 도메인과 SMTP Adapter에서 사용하는 9자리 오류 코드입니다. */
@Getter
@AllArgsConstructor
public enum EmailErrorCode implements GlobalErrorCode {
	EMAIL_ADDRESS_INVALID("EMAL00001", "이메일 주소가 올바르지 않습니다."),
	EMAIL_MESSAGE_INVALID("EMAL00002", "이메일 메시지가 올바르지 않습니다."),
	EMAIL_ATTACHMENT_INVALID("EMAL00003", "이메일 첨부파일이 올바르지 않습니다."),
	EMAIL_SEND_FAILED("EMAL00004", "이메일을 전송하지 못했습니다.");

	private final String code;
	private final String message;
}
