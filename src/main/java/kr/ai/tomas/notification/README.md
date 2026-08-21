# Notification Hexagonal

리포트 등 시스템 산출물을 알림 채널로 전송하는 독립 헥사고날 모듈입니다. 현재 지원하는 채널은 이메일(SMTP)이며, 카카오 알림톡·디스코드 등 채널이 늘어나면 채널별 도메인과 Out Adapter를 형제 패키지로 추가합니다. Application과 Domain은 SMTP 기술을 알지 않으며, 실제 메일 전송은 Out Adapter가 담당합니다.

## 패키지 구조

    notification
    ├── adapter
    │   ├── in
    │   │   ├── aop
    │   │   └── api
    │   └── out
    │       ├── channel
    │       │   └── email
    │       │       ├── config
    │       │       └── SmtpEmailAdapter.java
    │       └── persistence
    ├── application
    │   ├── command
    │   ├── port/in
    │   ├── port/out
    │   └── service
    └── domain
        └── email
            └── exception

채널을 추가할 때는 `domain/<채널>`, `adapter/out/channel/<채널>`, `NOTI.<채널>_delivery_history` 테이블을 채널 단위로 나란히 추가한다. 채널마다 필요한 수신자 정보와 이력 항목이 달라 단일 이력 테이블로 합치지 않는다.

## 발송 이력

이메일 발송 UseCase는 AOP를 통해 성공과 실패 결과를 자동으로 기록합니다.
발송 이력은 서비스 코드 NOTI와 동일한 NOTI 스키마의 채널별 테이블에 저장합니다.
발송 진입 시 `PREPARING`을 INSERT하고 SMTP 처리 결과에 따라 같은 복합키의
상태를 `SUCCESS` 또는 `FAILED`로 UPDATE합니다.

| 테이블 | 용도 |
| --- | --- |
| NOTI.EMAIL_DELIVERY_HISTORY | 원거래 복합키, 최종 상태, 마스킹된 수신자와 도메인 |

수신 주소의 @ 앞 로컬 파트는 앞 네 글자만 남기고 나머지를 별표로
치환합니다. 도메인은 검색과 통계를 위해 별도 컬럼으로 저장합니다.
본문, 제목, 첨부파일 내용과 SMTP 인증정보는 발송 이력에 저장하지 않습니다.
모든 이력 행은 `created_at`과 `updated_at`을 필수로 저장합니다.

## 호출 흐름

    API 또는 Event Listener
        → SendEmailUseCase
        → SendEmailService
        → SendEmailPort
        → SmtpEmailAdapter
        → SMTP Server

## 이메일 발송 API

local 프로필에서 POST /api/v1/emails로 이메일을 발송할 수 있습니다. 첨부파일의 content는 Base64 문자열로 전달하며, SMTP 전송이 완료되면 201 Created와 발송 결과를 반환합니다.

    {
      "recipients": ["customer@example.com"],
      "subject": "TOMAS 리포트",
      "body": "요청하신 리포트를 전달합니다.",
      "attachments": [
        {
          "fileName": "report.pdf",
          "contentType": "application/pdf",
          "content": "JVBERi0xLjQK"
        }
      ]
    }

## 설정

SMTP 인증정보는 저장소에 직접 기록하지 않고 환경변수로 주입합니다.

설정 키는 `notification.email.*`이며 값은 다음 환경변수로 주입합니다.

| 환경변수 | 기본값 | 의미 |
| --- | --- | --- |
| MAIL_HOST | localhost | SMTP 호스트 |
| MAIL_PORT | 1025 | SMTP 포트 |
| MAIL_USERNAME | 빈 값 | SMTP 사용자 이름 |
| MAIL_PASSWORD | 빈 값 | SMTP 비밀번호 |
| MAIL_SENDER_ADDRESS | noreply@tomas.local | 발신 주소 |
| MAIL_SENDER_NAME | TOMAS | 발신자 이름 |
| MAIL_SMTP_AUTH | false | SMTP 인증 사용 여부 |
| MAIL_SMTP_START_TLS | false | STARTTLS 사용 여부 |
| MAIL_SMTP_CONNECTION_TIMEOUT_MILLIS | 5000 | SMTP 연결 제한 시간(ms) |
| MAIL_SMTP_READ_TIMEOUT_MILLIS | 5000 | SMTP 응답 읽기 제한 시간(ms) |
| MAIL_SMTP_WRITE_TIMEOUT_MILLIS | 5000 | SMTP 데이터 전송 제한 시간(ms) |

로컬 기본값은 Mailpit 또는 MailHog처럼 1025 포트를 사용하는 개발용 SMTP 서버와 연결할 수 있습니다.

## 도메인 정책

| 항목 | 정책 |
| --- | --- |
| 이메일 주소 | 필수값이며 표준 로컬 파트와 도메인 형식을 검증하고 최대 254자로 제한 |
| 수신자 | 중복 주소를 제거한 후 메시지당 1명으로 제한 |
| 제목 | 필수값이며 앞뒤 공백을 제거하고 최대 200자로 제한 |
| 본문 | 필수값이며 최대 100,000자로 제한 |
| 첨부파일 이름 | 필수값이며 최대 255자, 경로 구분자와 현재·상위 경로 이름 사용 금지 |
| Content-Type | 구체적인 type/subtype 형식만 허용하고 와일드카드 금지 |
| 첨부파일 크기 | 파일 한 개당 최대 10MiB |
| 첨부파일 데이터 | 생성과 조회 시 방어적 복사 적용 |
