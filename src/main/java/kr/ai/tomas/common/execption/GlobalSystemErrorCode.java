package kr.ai.tomas.common.execption;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum GlobalSystemErrorCode implements GlobalErrorCode {
	UNEXPECTED_ERROR("GLOB00001", "처리되지 않은 시스템 오류가 발생했습니다.");

	private final String code;
	private final String message;
}
