# JaCoCo 커버리지 리포트 확인 가이드

## 리포트 생성

프로젝트 루트에서 전체 테스트를 실행합니다.

```shell
./gradlew test
```

`test` 작업이 끝나면 `jacocoTestReport`가 자동 실행되어 HTML과 XML 리포트를 생성하고,
`jacocoTestCoverageVerification`이 라인 커버리지 기준을 검증합니다.

리포트만 다시 생성하려면 다음 명령을 사용할 수 있습니다. 이 작업은 필요한 테스트도 함께 실행합니다.

```shell
./gradlew jacocoTestReport
```

## HTML 리포트 확인

생성된 다음 파일을 브라우저에서 엽니다.

```text
build/reports/jacoco/test/html/index.html
```

macOS 터미널에서는 다음 명령으로 바로 열 수 있습니다.

```shell
open build/reports/jacoco/test/html/index.html
```

IntelliJ IDEA에서는 프로젝트 창에서
`build/reports/jacoco/test/html/index.html`을 찾아 우클릭한 뒤 `Open In > Browser`를 선택합니다.

HTML 리포트에서는 패키지와 클래스별 명령어, 분기, 라인 커버리지를 확인할 수 있습니다.
XML 리포트는 다음 위치에 생성되며 CI 또는 정적 분석 도구 연동에 사용할 수 있습니다.

```text
build/reports/jacoco/test/jacocoTestReport.xml
```

## 커버리지 검증 실패 시

현재 프로젝트는 제외 대상 이외의 라인 커버리지 `100%`를 요구합니다. 기준 미달로 빌드가 실패하더라도
HTML 리포트는 먼저 생성되므로 같은 경로의 `index.html`에서 미실행 라인을 확인할 수 있습니다.
