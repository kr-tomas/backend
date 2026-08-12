# Markdown Object Model

이 패키지는 리포트가 Markdown 문자열 문법을 직접 조립하지 않도록 문서 구조와 렌더링 규칙을 객체로 제공합니다.
Spring, 파일 시스템, PDF 변환기에는 의존하지 않습니다.

## 설계 원칙

- `MarkdownContent`가 `List<MarkdownPage>`를 소유하고 페이지 순서와 페이지 나눔을 관리합니다.
- `MarkdownPage`는 A4 한 페이지의 블록 순서와 불필요한 빈 줄 제거를 담당합니다.
- 모든 삽입 요소는 `MarkdownElement`를 구현합니다.
- 객체 자체를 생성하고 메서드 체이닝으로 설정하며 별도의 Builder 객체를 사용하지 않습니다.
- `MarkdownTable`이 열 개수, 정렬 마커, 셀 이스케이프와 코드 셀 표현을 책임집니다.
- `MarkdownImage`가 이미지 크기, 여백, 패딩과 정렬 옵션을 타입으로 제한합니다.
- 유효하지 않은 입력은 Reporting 공통 정책에 따라 `ReportingException`으로 변환합니다.

## 문서 생성

```java
MarkdownContent document = MarkdownContent.create()
	.heading1("계좌 리포트", true)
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

## A4 페이지와 제목

- 문서는 생성 시 빈 A4 페이지 한 장을 가지며 `pages()`로 불변 페이지 목록을 조회할 수 있습니다.
- `heading1(text, includeLogo)`는 비어 있지 않은 기존 페이지 다음에 새 A4 페이지를 만들고 H1을 추가합니다.
- `includeLogo`가 `true`이면 H1 바로 앞에 TOMAS 로고를 추가하고, `false`이면 제목만 추가합니다.
- `pageBreak()` 또는 `MarkdownPageBreak.INSTANCE`로 명시적인 새 페이지를 시작합니다.
- H2와 H3는 PDF에서 바로 다음 블록과 함께 이동하고, 긴 본문은 여러 페이지에 걸쳐 분할됩니다.
- 시작·끝의 빈 줄, 연속된 빈 줄과 페이지 나눔 주변의 불필요한 빈 줄은 출력에서 제거합니다.

## 목록, 강조, 링크와 수평선

- `MarkdownList.unordered()`는 `-` 목록을 생성합니다.
- `MarkdownList.ordered()`는 항목 순서대로 `1.`, `2.` 번호를 생성합니다.
- `MarkdownList.alphabetic()`은 항목 순서대로 `a.`, `b.` 문자를 생성합니다.
- 각 목록 항목에 다른 `MarkdownList`를 전달하여 숫자·영문 목록을 서로 중첩할 수 있습니다.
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

`estimatedHeightMillimeters()`는 이미지의 절대 높이와 상하 margin·padding을 A4 배치 계산에 사용할 수
있도록 mm로 환산합니다. 비율 단위처럼 실제 높이를 확정할 수 없는 경우에는 빈 값을 반환합니다.

## 확장 방법

새 문법은 `MarkdownElement`를 구현한 뒤 `MarkdownContent.add`로 삽입합니다. 문서 조립 코드나 기존 요소를
수정할 필요가 없습니다. 별도 오픈소스 모듈로 추출할 때는 `reporting.markdown` 패키지를 이동하고,
프로젝트 정책에 묶인 `ReportingException` 매핑만 독립 예외 타입으로 교체하면 됩니다.
