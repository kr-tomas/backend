# Email Hexagonal

리포트 등 시스템 산출물을 이메일로 전송하는 독립 헥사고날 모듈입니다. Application과 Domain은 SMTP 기술을 알지 않으며, 실제 메일 전송은 Out Adapter가 담당합니다.

## 패키지 구조

    email
    ├── adapter/out/smtp
    │   ├── config
    │   └── SmtpEmailAdapter.java
    ├── application
    │   ├── command
    │   ├── port/in
    │   ├── port/out
    │   └── service
    └── domain
        └── exception

## 호출 흐름

    API 또는 Event Listener
        → SendEmailUseCase
        → SendEmailService
        → SendEmailPort
        → SmtpEmailAdapter
        → SMTP Server

## 설정

SMTP 인증정보는 저장소에 직접 기록하지 않고 환경변수로 주입합니다.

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

로컬 기본값은 Mailpit 또는 MailHog처럼 1025 포트를 사용하는 개발용 SMTP 서버와 연결할 수 있습니다.

## 도메인 정책

| 항목 | 정책 |
| --- | --- |
| 이메일 주소 | 필수값이며 표준 로컬 파트와 도메인 형식을 검증하고 최대 254자로 제한 |
| 수신자 | 다중 수신자를 지원하고 중복 주소를 제거하며 메시지당 최대 50명으로 제한 |
| 제목 | 필수값이며 앞뒤 공백을 제거하고 최대 200자로 제한 |
| 본문 | 필수값이며 최대 100,000자로 제한 |
| 첨부파일 이름 | 필수값이며 최대 255자, 경로 구분자와 현재·상위 경로 이름 사용 금지 |
| Content-Type | 구체적인 type/subtype 형식만 허용하고 와일드카드 금지 |
| 첨부파일 크기 | 파일 한 개당 최대 10MiB |
| 첨부파일 데이터 | 생성과 조회 시 방어적 복사 적용 |
