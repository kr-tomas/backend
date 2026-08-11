# Common Exception Contract

모든 업무 모듈이 동일한 오류 코드와 예외 구조를 사용하도록 최소 계약을 제공합니다. 기능별 오류 코드는 각 기능 또는 업무 모듈의 `exception` 패키지에서 관리합니다.

## 구성요소

- `GlobalErrorCode`: 9자리 오류 코드와 사용자 메시지 계약
- `GlobalException`: 오류 코드와 메시지를 보유하는 공통 RuntimeException
- `GlobalSystemErrorCode`: 분류할 수 없는 시스템 오류 코드

## 사용 예시

```java
public enum TradingErrorCode implements GlobalErrorCode {
    ACCOUNT_NOT_FOUND("TRAD00001", "계좌를 찾을 수 없습니다.");
}

public class TradingException extends GlobalException {
    public TradingException(TradingErrorCode errorCode) {
        super(errorCode);
    }
}
```

## 의존성 및 이동

- 외부 의존성: Lombok
- 이 폴더는 다른 Common 기능보다 먼저 복사하는 기반 기능입니다.
- 오류 코드는 프로젝트 규칙에 맞게 고유성을 보장해야 합니다.

