# Markdown Object Model

이 패키지는 리포트가 Markdown 문자열 문법을 직접 조립하지 않도록 문서 구조와 렌더링 규칙을 객체로 제공합니다.
Spring, 파일 시스템, PDF 변환기에는 의존하지 않습니다.

## 설계 원칙

- `MarkdownContent`가 블록의 순서, 블록 간 빈 줄과 문서 마지막 개행을 관리합니다.
- 모든 삽입 요소는 `MarkdownElement`를 구현합니다.
- 객체 자체를 생성하고 메서드 체이닝으로 설정하며 별도의 Builder 객체를 사용하지 않습니다.
- `MarkdownTable`이 열 개수, 정렬 마커, 셀 이스케이프와 코드 셀 표현을 책임집니다.
- `MarkdownImage`가 이미지 크기, 여백, 패딩과 정렬 옵션을 타입으로 제한합니다.
- 유효하지 않은 입력은 Reporting 공통 정책에 따라 `ReportingException`으로 변환합니다.

## 문서 생성

```java
MarkdownContent document = MarkdownContent.create()
	.heading(1, "계좌 리포트")
	.paragraph(MarkdownText.create()
		.text("자세한 내용은 ")
		.link("공식 사이트", "https://example.com/report")
		.text("에서 확인하세요."))
	.quote(MarkdownText.create().text("누적 수익률: ")
		.append(MarkdownText.create().boldColor("+10%", MarkdownTextColor.RED)))
	.add(MarkdownList.unordered().item("국내주식").item("해외주식"))
	.add(MarkdownHorizontalRule.INSTANCE);

String markdown = document.toMarkdown();
```

제목 레벨은 1~6만 허용하고, 문단·인용문·목록에는 비어 있지 않은 내용이 필요합니다.

## 목록, 강조, 링크와 수평선

- `MarkdownList.unordered()`는 `-` 목록을 생성합니다.
- `MarkdownList.ordered()`는 항목 순서대로 `1.`, `2.` 번호를 생성합니다.
- `MarkdownText.bold`와 `italic`은 굵게 및 기울임 문자를 생성합니다.
- `MarkdownText.color`와 `boldColor`는 임의의 문자에 `RED`, `BLUE` 색상을 적용합니다.
- `MarkdownText.link`는 `http`, `https` 절대 URL만 허용하며 라벨과 URL을 안전하게 변환합니다.
- `MarkdownHorizontalRule.INSTANCE`는 블록 사이에 `---` 수평선을 생성합니다.
- 문자열 안의 역슬래시, 대괄호, 꺾쇠괄호와 백틱은 일반 텍스트로 표시되도록 이스케이프합니다.

## 표 생성

```java
MarkdownTable table = MarkdownTable.of(
	Column.left("종목"),
	Column.right("평가 금액"),
	Column.center("상태"))
	.row(Cell.text("삼성전자"),
		Cell.inline(MarkdownText.create().color("+100,000 원", MarkdownTextColor.RED)),
		Cell.code("ACTIVE"));

document.add(table);
```

- `Column.left`, `center`, `right`가 각각 `:---`, `:---:`, `---:`을 생성합니다.
- 모든 행은 헤더와 같은 수의 셀을 가져야 합니다.
- 일반 셀과 코드 셀을 구분하며 `|`, 역슬래시, 개행을 안전하게 변환합니다.
- `Cell.inline`은 색상, 강조, 링크가 조합된 `MarkdownInline` 객체를 셀에 직접 추가합니다.
- 값 객체는 `Cell.text(Object)`에서 문자열로 변환되므로 숫자와 날짜도 직접 전달할 수 있습니다.

## 이미지와 빈 줄

```java
MarkdownImage image = MarkdownImage.of("증권사 로고", "broker.png")
	.width(ImageLength.pixels(160))
	.margin(ImageMargin.all(ImageLength.pixels(16)))
	.padding(ImagePadding.all(ImageLength.pixels(4)))
	.alignment(ImageAlignment.CENTER);

document.add(image).add(MarkdownBlankLine.one());
```

## 확장 방법

새 문법은 `MarkdownElement`를 구현한 뒤 `MarkdownContent.add`로 삽입합니다. 문서 조립 코드나 기존 요소를
수정할 필요가 없습니다. 별도 오픈소스 모듈로 추출할 때는 `reporting.markdown` 패키지를 이동하고,
프로젝트 정책에 묶인 `ReportingException` 매핑만 독립 예외 타입으로 교체하면 됩니다.
