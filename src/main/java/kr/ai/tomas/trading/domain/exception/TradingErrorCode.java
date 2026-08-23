package kr.ai.tomas.trading.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TradingErrorCode implements GlobalErrorCode {
	UNSUPPORTED_BROKER("BROK00001", "지원하지 않는 증권사 코드입니다."),
	ACCOUNT_NOT_FOUND("BROK00002", "조회할 증권 계좌가 없습니다."),
	TOSS_API_CALL_FAILED("BROK00003", "증권사 API 호출에 실패했습니다."),
	TOSS_API_RESPONSE_INVALID("BROK00004", "증권사 API 응답이 올바르지 않습니다."),
	TOSS_RATE_LIMIT_EXCEEDED("BROK00005", "증권사 API 호출 한도를 초과했습니다."),
	TOSS_AUTHENTICATION_FAILED("BROK00006", "증권사 API 인증에 실패했습니다."),
	UNSUPPORTED_SYMBOL("BROK00007", "지원하지 않는 종목 코드입니다."),
	UNSUPPORTED_MARKET("BROK00008", "지원하지 않는 마켓입니다."),
	UNSUPPORTED_CANDLE_INTERVAL("BROK00009", "지원하지 않는 캔들 주기입니다."),
	UNSUPPORTED_TREND_INTERVAL("BROK00010", "지원하지 않는 수급 동향 주기입니다."),
	UNSUPPORTED_CURRENCY("BROK00011", "지원하지 않는 통화입니다."),
	SYMBOL_COUNT_EXCEEDED("BROK00012", "한 번에 조회할 수 있는 종목 수를 초과했습니다."),
	CANDLE_COUNT_EXCEEDED("BROK00013", "한 번에 조회할 수 있는 캔들 수를 초과했습니다."),
	STOCK_NOT_FOUND("BROK00014", "조회할 종목 정보가 없습니다."),
	MARKET_CALENDAR_NOT_FOUND("BROK00015", "조회할 시장 운영 일정이 없습니다."),
	EXCHANGE_RATE_NOT_FOUND("BROK00016", "조회할 환율 정보가 없습니다."),
	ORDER_EXECUTION_DISABLED("BROK00017", "주문 실행이 비활성화되어 있습니다."),
	ORDER_REQUEST_INVALID("BROK00018", "주문 요청 값이 올바르지 않습니다."),
	ORDER_NOT_FOUND("BROK00019", "조회할 주문이 없습니다."),
	ORDER_ALREADY_FILLED("BROK00020", "이미 체결이 완료된 주문입니다."),
	ORDER_CONFIRM_HIGH_VALUE_REQUIRED("BROK00021", "고액 주문 확인이 필요합니다."),
	ORDER_MAX_AMOUNT_EXCEEDED("BROK00022", "주문 가능 금액 한도를 초과했습니다."),
	ORDER_OUTSIDE_REGULAR_HOURS("BROK00023", "정규장 시간에만 접수할 수 있는 주문입니다."),
	DUPLICATE_ORDER_REQUEST("BROK00024", "이미 접수된 주문 요청입니다."),
	ORDER_RESULT_UNCERTAIN("BROK00025", "주문 결과를 확인할 수 없습니다."),
	CLIENT_ORDER_ID_INVALID("BROK00026", "주문 요청 식별자 형식이 올바르지 않습니다."),
	CONDITIONAL_ORDER_NOT_FOUND("BROK00027", "조회할 조건 주문이 없습니다."),
	UNSUPPORTED_RANKING_TYPE("BROK00028", "지원하지 않는 랭킹 유형입니다."),
	UNSUPPORTED_RANKING_DURATION("BROK00029", "지원하지 않는 랭킹 기간입니다."),
	TOSS_API_REQUEST_REJECTED("BROK00030", "증권사가 요청을 거부했습니다."),
	ORDER_SIMULATION_FAILED("BROK00031", "모의 주문 실행에 실패했습니다."),
	ORDER_AMENDMENT_NOT_ALLOWED("BROK00032", "정정할 수 없는 주문입니다."),
	DUPLICATE_ORDER_AMENDMENT("BROK00033", "이미 접수된 주문 정정 요청입니다."),
	ORDER_CANCELLATION_NOT_ALLOWED("BROK00034", "취소할 수 없는 주문입니다."),
	DUPLICATE_ORDER_CANCELLATION("BROK00035", "이미 접수된 주문 취소 요청입니다."),
	TRADING_PROMPT_UNREADABLE("BROK00036", "매매 판단 프롬프트 파일을 읽을 수 없습니다.");

	private final String code;
	private final String message;
}
