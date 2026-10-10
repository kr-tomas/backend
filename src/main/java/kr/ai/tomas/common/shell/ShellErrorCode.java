package kr.ai.tomas.common.shell;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Shell 명령 실행 실패를 사용자에게 설명하기 위한 오류 코드입니다. */
@Getter
@AllArgsConstructor
public enum ShellErrorCode implements GlobalErrorCode {
	INPUT_CANCELLED("SHEL00001", "명령 입력을 취소했습니다."),
	INPUT_CLOSED("SHEL00002", "입력이 종료되어 명령을 중단했습니다."),
	INVALID_INPUT("SHEL00003", "입력 값이 올바르지 않습니다."),
	EXTERNAL_API_FAILED("SHEL00004", "외부 서비스 연동에 실패했습니다."),
	DATABASE_FAILED("SHEL00005", "데이터 저장소 처리에 실패했습니다.");

	private final String code;
	private final String message;
}
