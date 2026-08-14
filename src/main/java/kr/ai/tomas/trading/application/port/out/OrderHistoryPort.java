package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;

/** 주문 요청과 결과 이력을 저장하는 Out Port입니다. */
public interface OrderHistoryPort {
	/**
	 * 주문 이력을 준비 상태로 최초 저장합니다.
	 *
	 * @param command 준비 상태 저장 명령
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 동일한 clientOrderId로 이미 접수된 경우
	 */
	void prepare(RecordOrderHistoryCommand.Prepare command);

	/**
	 * 준비된 주문 이력을 성공 또는 실패 결과로 갱신합니다.
	 *
	 * @param command 결과 갱신 명령
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 갱신할 준비 이력이 없는 경우
	 */
	void complete(RecordOrderHistoryCommand.Complete command);

	void prepareAmendment(RecordOrderHistoryCommand.PrepareAmendment command);

	void completeAmendment(RecordOrderHistoryCommand.CompleteAmendment command);
}
