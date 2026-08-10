package kr.ai.tomas.common.event.exception;

import kr.ai.tomas.common.execption.GlobalException;
import lombok.Getter;

@Getter
public class EventException extends GlobalException {
	/**
	 * 이벤트 오류 코드로 예외를 생성합니다.
	 *
	 * @param errorCode 이벤트 오류 코드
	 */
	public EventException(final EventErrorCode errorCode) {
		super(errorCode);
	}
}
