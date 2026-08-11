package kr.ai.tomas.trading.event;

/** 모듈 간 이벤트에서 전달하는 증권사 식별 정보입니다. */
public record BrokerSnapshot(String code) {
}
