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
