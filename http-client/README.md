# TOMAS API 실행 모음

IntelliJ IDEA의 HTTP Client로 현재 Controller에 노출된 모든 API를 실행한다.

## 시작

1. `TomasApplication` 실행 구성의 Active profiles를 `local`로 설정하거나 터미널에서 아래 명령을 실행한다.

   ```shell
   SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
   ```

2. `http-client/http-client.env.json`의 계좌, 이메일, 종목 값을 로컬 테스트 값으로 수정한다.
3. `.http` 파일을 열고 상단의 실행 환경에서 `local`을 선택한다.
4. 요청 왼쪽의 실행 아이콘을 누르거나 `⌥↩`로 실행한다.

## 파일

- `analysis-exchange.http`: 공포·탐욕 지수, 기준금리, 환율
- `trading-account.http`: 계좌, 잔액, 보유 종목
- `trading-market.http`: 시장 일정, 시세, 캔들, 체결, 호가, 가격 제한, 종목 정보
- `trading-order.http`: 주문, 정정, 취소
- `reporting.http`: Markdown, PDF, 포트폴리오·거시경제 리포트, 리포트 이메일
- `notification-email.http`: 알림(이메일 채널) 발송

## 실행 조건

- `local` 프로필에서 실제 주문은 차단되고 주문 접수는 모의 결과를 반환한다.
- 계좌·시세·종목·시장 조회와 주문 정정·취소 전 원주문 조회는 토스증권 API 인증정보가 필요하다. `application.yml` 또는 실행 환경에 토스 Client ID/Secret을 설정한다.
- 정정·취소의 `orderId`에는 토스증권이 실제 발급한 주문 ID가 필요하다. 모의 주문의 `SIM-...` ID는 토스증권 원주문 조회에 사용할 수 없다.
- 이메일 API는 로컬 SMTP 서버가 필요하다. 기본 주소는 `localhost:1025`다.
- 리포트 이메일은 먼저 생성이 끝난 PDF의 `reportId`가 필요하다. 비동기 생성 완료 후 환경 파일의 `reportId`를 갱신한다.
- 비밀값은 이 폴더에 저장하지 않는다. HTTP 요청에는 애플리케이션 API 호출에 필요한 비민감 예시만 둔다.

## 전체 API 누락 확인

Controller 매핑 목록은 다음 명령으로 확인한다.

```shell
rg -n '@(RequestMapping|GetMapping|PostMapping|PutMapping|PatchMapping|DeleteMapping)' src/main/java
```
