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

PDF는 A4 크기, 나눔고딕, 페이지 번호, 제목·표·인용문·코드 스타일을 적용합니다. 안전한 변환을 위해 Markdown에 포함된 외부 이미지와 리소스는 불러오지 않습니다.
