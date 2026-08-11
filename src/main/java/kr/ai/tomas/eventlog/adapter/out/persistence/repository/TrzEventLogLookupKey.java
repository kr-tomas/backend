package kr.ai.tomas.eventlog.adapter.out.persistence.repository;

import java.util.UUID;

/**
 * 동일 거래 이벤트의 마지막 메서드 순번을 조회하기 위한 복합 조건입니다.
 *
 * @param transactionEventId 거래 이벤트 UUID
 * @param transactionDate 거래 일자
 * @param transactionTime 거래 시작 시각
 * @param sequenceNumber 거래 이벤트 순번
 */
public record TrzEventLogLookupKey(
	UUID transactionEventId,
	String transactionDate,
	String transactionTime,
	String sequenceNumber
) {
}
