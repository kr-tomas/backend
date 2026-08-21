package kr.ai.tomas.notification.domain.email.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 이메일 도메인과 SMTP Adapter에서 사용하는 9자리 오류 코드입니다. */
@Getter
@AllArgsConstructor
public enum EmailErrorCode implements GlobalErrorCode {
	EMAIL_ADDRESS_INVALID("NOTI00001", "이메일 주소가 올바르지 않습니다."),
	EMAIL_MESSAGE_INVALID("NOTI00002", "이메일 메시지가 올바르지 않습니다."),
	EMAIL_ATTACHMENT_INVALID("NOTI00003", "이메일 첨부파일이 올바르지 않습니다."),
	EMAIL_SEND_FAILED("NOTI00004", "이메일을 전송하지 못했습니다."),
	EMAIL_ADDRESS_REQUIRED("NOTI00005", "이메일 주소는 필수입니다."),
	EMAIL_RECIPIENT_LIMIT_EXCEEDED("NOTI00006", "이메일 수신자는 1명만 지정할 수 있습니다."),
	EMAIL_SUBJECT_TOO_LONG("NOTI00007", "이메일 제목은 최대 200자까지 입력할 수 있습니다."),
	EMAIL_BODY_TOO_LONG("NOTI00008", "이메일 본문은 최대 100,000자까지 입력할 수 있습니다."),
	EMAIL_ATTACHMENT_TOO_LARGE("NOTI00009", "이메일 첨부파일은 파일당 최대 10MiB까지 허용됩니다."),
	EMAIL_DELIVERY_RESULT_INVALID("NOTI00010", "이메일 발송 결과가 올바르지 않습니다."),
	EMAIL_SMTP_AUTHENTICATION_FAILED("NOTI00011", "SMTP 인증에 실패했습니다."),
	EMAIL_SMTP_CONNECTION_FAILED("NOTI00012", "SMTP 서버에 연결하지 못했습니다."),
	EMAIL_DELIVERY_HISTORY_STORAGE_FAILED("NOTI00013", "이메일 발송 이력을 저장하지 못했습니다.");

	private final String code;
	private final String message;
}
