# Reporting Markdown 문서 저장

`reporting` 모듈은 Markdown 문서를 생성하고 외부 저장소에 저장합니다.

## API

```http
POST /api/v1/reporting/markdown-documents
Content-Type: application/json
```

```json
{
  "fileName": "market-report.md",
  "content": "# 시장 분석 리포트\n\n리포트 내용"
}
```

성공하면 HTTP `201 Created`와 저장된 파일 정보를 반환합니다.

```json
{
  "fileName": "market-report.md",
  "sizeInBytes": 52
}
```

기본 저장 위치는 애플리케이션 실행 디렉터리의 `reports/markdown`입니다. 다음 설정으로 변경할 수 있습니다.

```yaml
reporting:
  markdown:
    storage-path: reports/markdown
```

파일명은 경로를 포함할 수 없으며 `.md` 확장자를 사용해야 합니다. 동일한 파일명이 이미 존재하면 기존 문서를 덮어씁니다.

## PDF 변환 API

저장된 Markdown 파일명으로 PDF 변환을 요청합니다.

```http
POST /api/v1/reporting/pdf-documents
Content-Type: application/json
```

```json
{
  "markdownFileName": "market-report.md"
}
```

성공하면 HTTP `201 Created`와 생성된 PDF 정보를 반환합니다.

```json
{
  "fileName": "market-report.pdf",
  "sizeInBytes": 15342
}
```

PDF는 기본적으로 `output/pdf`에 저장되며 다음 설정으로 변경할 수 있습니다.

```yaml
reporting:
  pdf:
    storage-path: reports/pdf
```

PDF는 A4 크기, Pretendard, 페이지 번호, 제목·표·인용문·코드 스타일을 적용합니다. 외부 리소스는 차단하며
토스증권 한글·영문 로고는 `classpath:img`에서 읽어 PDF에 직접 포함합니다.

이미지는 옵션 문자열이나 Builder를 사용하지 않고 `MarkdownImage` 객체로 생성합니다. 현재 가로, 세로, 마진, 패딩과
왼쪽·가운데·오른쪽 정렬을 지원합니다.

```java
MarkdownImage.of("이미지 설명", "logo.png")
	.width(ImageLength.pixels(320))
	.height(ImageLength.pixels(80))
	.margin(ImageMargin.verticalHorizontal(ImageLength.pixels(16), ImageLength.pixels(8)))
	.padding(ImagePadding.all(ImageLength.pixels(4)))
	.alignment(ImageAlignment.CENTER)
	.toMarkdown();
```

- `width`, `height`: `ImageLength` 팩터리로 단위가 포함된 값을 생성합니다.
- `margin`, `padding`: 전체 또는 상하·좌우 값을 타입으로 구성합니다.
- `alignment`: `LEFT`, `CENTER`, `RIGHT` 중 하나를 사용합니다.
- 지원하지 않는 속성이나 올바르지 않은 값은 PDF 스타일에 적용하지 않습니다.

문서와 표도 `reporting.markdown` 패키지의 객체가 Markdown 문법과 개행을 관리합니다.

```java
MarkdownTable table = MarkdownTable.of(
	Column.left("항목"),
	Column.right("금액"))
	.row(Cell.text("평가 금액"), Cell.text("100,000 원"));

String markdown = TomasReportContent.create()
	.heading1("리포트", true)
	.add(table)
	.toMarkdown();
```

리포트 문서는 `TomasReportContent.create()`로 시작합니다. 반환되는 `MarkdownContent`는 A4 규격의
`List<MarkdownPage>`를 소유합니다. `heading1(title, true)`는 새 페이지의 H1 앞에 `img/logo-tomas.png`를
배치하고, `false`는 로고를 제외합니다. PDF 변환 시 클래스패스 이미지는 데이터 URI로 포함됩니다.

## 토스증권 포트폴리오 리포트 API

현재 토스증권 계좌 목록에서 첫 번째 계좌의 매수 가능 금액과 보유 종목을 조회하고 Markdown 및 PDF 리포트를 생성합니다.

```http
POST /api/v1/reporting/portfolio-reports
```

성공하면 HTTP `201 Created`와 생성된 문서 정보를 반환합니다.

```json
{
  "orgEventId": "2026081012000000REPT...00",
  "trzEventId": "2026081012000000REPT...03",
  "reportId": "20260810-120000-TOSS-1234567890",
  "markdownFileName": "20260810-120000-TOSS-1234567890.md",
  "pdfFileName": "20260810-120000-TOSS-1234567890.pdf",
  "pdfSizeInBytes": 24576,
  "createdAt": "2026-08-10T03:00:00Z"
}
```

리포트에는 전체 계좌번호, 계좌 요약, 통화별 평가 금액과 손익, 보유 종목별 평가 정보가 포함됩니다.
보유 종목은 한국장, 미국장, 기타 시장 순서로 구분되며 각 시장별 투자 원금, 평가 금액, 누적 손익,
오늘 손익과 합산 수익률을 함께 제공합니다. 리포트 ID와 파일명은 `날짜-시간-증권사-계좌번호` 형식을 사용합니다.
# Reporting Hexagonal

리포트 생성, PDF 저장·조회와 리포트 전달 오케스트레이션을 담당합니다.
리포트 이메일 발송 시 reporting이 PDF를 조회한 후 email::api의
SendEmailUseCase를 호출합니다. email 모듈은 reporting과 파일 저장 경로를
알지 않습니다.

## 리포트 이메일 발송 흐름

    SendReportEmailUseCase
        → FindReportPdfUseCase
        → ReportPdfPort
        → LocalReportPdfAdapter
        → ReportPdfDocument
        → SendEmailUseCase
        → SMTP Adapter

거시경제 리포트와 증권 계좌 리포트는 모두 리포트 ID에 .pdf를 붙인
파일명으로 조회합니다. 이메일로 발송할 PDF는 최대 10MiB까지 허용합니다.

## 리포트 이메일 발송 API

local 프로필에서 생성된 리포트 PDF 이메일 발송을 비동기로 접수합니다.
API는 실제 SMTP 발송을 기다리지 않고 HTTP 202 Accepted와 요청 식별자 및
접수 시각을 반환합니다.

## 거시경제 리포트 정기 발송

거시경제 리포트는 기본적으로 매일 오전 8시(`Asia/Seoul`)에 기존 비동기 생성 흐름을 시작합니다.
생성된 PDF는 설정된 모든 수신자에게 발송합니다. 수신자가 비어 있으면 실행을 건너뜁니다.
한국장과 미국장이 모두 휴장인 날에도 리포트를 생성하지 않습니다.

```text
MACROECONOMIC_REPORT_CRON=0 0 8 * * *
MACROECONOMIC_REPORT_ZONE=Asia/Seoul
MACROECONOMIC_REPORT_RECIPIENTS=first@example.com,second@example.com
```

CNN과 New York Fed 조회 실패는 기존 Client 재시도 정책을 사용하고, 이메일 발송 실패는 재시도하지 않고
이벤트 로그와 이메일 발송 이력에 기록합니다.

```http
POST /api/v1/reports/20260812-macroeconomic-report/email
Content-Type: application/json
```

```json
{
  "email": "customer@example.com"
}
```

```json
{
  "requestId": "6ff84eb4-e708-4e74-8447-e20e9ec78780",
  "reportId": "20260812-macroeconomic-report",
  "status": "ACCEPTED",
  "requestedAt": "2026-08-12T03:00:00Z"
}
```
