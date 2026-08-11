package kr.ai.tomas.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class GlobalException extends RuntimeException {
	private final String code;
	private final String message;

	public GlobalException(GlobalErrorCode globalErrorCode) {
		this.code = globalErrorCode.getCode();
		this.message = globalErrorCode.getMessage();
	}
}