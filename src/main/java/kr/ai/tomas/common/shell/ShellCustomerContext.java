package kr.ai.tomas.common.shell;

import kr.ai.tomas.common.persistence.ObjectId;

/** 현재 Shell에서 선택한 고객을 애플리케이션 실행 동안 유지합니다. */
public class ShellCustomerContext {
	private ObjectId customerId;
	private String nickname;

	public void use(final ObjectId customerId) {
		use(customerId, null);
	}

	public void use(final ObjectId customerId, final String nickname) {
		this.customerId = customerId;
		this.nickname = nickname;
	}

	public ObjectId customerId() {
		if (customerId == null) {
			throw new IllegalStateException("활성 고객이 없습니다. customer use를 실행하세요.");
		}
		return customerId;
	}

	public String nickname() {
		return nickname == null ? "미선택" : nickname;
	}
}
