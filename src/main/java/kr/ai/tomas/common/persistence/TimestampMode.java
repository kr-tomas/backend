package kr.ai.tomas.common.persistence;

/** {@link ObjectId} 생성 시 타임스탬프를 그대로 노출할지 해시로 감출지 결정합니다. */
public enum TimestampMode {
	/** 타임스탬프를 yyyyMMddHHmmss 그대로 노출합니다. */
	VISIBLE,
	/** 타임스탬프를 SHA-256 해시로 감춥니다. */
	HIDDEN
}