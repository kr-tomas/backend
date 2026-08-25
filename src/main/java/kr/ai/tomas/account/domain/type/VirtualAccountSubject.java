package kr.ai.tomas.account.domain.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum VirtualAccountSubject {
	BASIC("01", "기본 계좌");

	private final String code;
	private final String description;

	public String label() {
		return code + " - " + description;
	}
}
