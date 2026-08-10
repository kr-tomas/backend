# 미국 단기금리 (Reference Rates) API 응답 분석

## 1. 개요

> [https://markets.newyorkfed.org/api/rates/all/latest.json](https://markets.newyorkfed.org/api/rates/all/latest.json)

해당 API 응답은 미국 단기 자금시장의 주요 기준금리 (Reference Rates)를 제공한다.

응답의 `refRates` 배열에는 다음 지표가 포함되어 있다.

- SOFRAI: SOFR Averages & Index
- EFFR: Effective Federal Funds Rate
- OBFR: Overnight Bank Funding Rate
- TGCR: Tri-Party General Collateral Rate
- BGCR: Broad General Collateral Rate
- SOFR: Secured Overnight Financing Rate

---

## 2. 주요 지표

| Type   | 정식 명칭                         |          현재 값 | 의미                                           |
|--------|-----------------------------------|-----------------:|------------------------------------------------|
| SOFRAI | SOFR Averages & Index             | Index 1.25388891 | SOFR의 기간별 평균 및 누적 복리 지수           |
| EFFR   | Effective Federal Funds Rate      |            3.63% | 미국 은행 간 무담보 초단기 금리                |
| OBFR   | Overnight Bank Funding Rate       |            3.63% | 미국 은행의 광범위한 익일물 무담보 조달금리    |
| TGCR   | Tri-Party General Collateral Rate |            3.63% | 삼자간 국채 담보 Repo 시장의 금리              |
| BGCR   | Broad General Collateral Rate     |            3.63% | TGCR보다 넓은 범위의 국채 담보 Repo 금리       |
| SOFR   | Secured Overnight Financing Rate  |            3.65% | 미국 국채 담보 익일물 시장을 대표하는 기준금리 |

시장 분석 관점에서는 특히 **EFFR와 SOFR**이 중요하다.

---

# 3. EFFR

## Effective Federal Funds Rate

EFFR은 미국 은행들이 서로 초단기로 자금을 빌리고 빌려줄 때 형성되는 실효 연방기금금리다.

### 현재 데이터

- EFFR: **3.63%**
- 연준 목표금리 하단: **3.50%**
- 연준 목표금리 상단: **3.75%**
- 거래량: **1,130억 달러**

연준 목표금리의 중앙값은 다음과 같다.

(3.50 + 3.75) / 2 = 3.625%

현재 EFFR 3.63%는 목표범위의 거의 정확한 중앙에 위치한다.

### 해석

현재 연준의 정책금리가 실제 단기 자금시장에 정상적으로 전달되고 있다고 볼 수 있다.

EFFR가 연준 목표범위에서 크게 벗어나는 현상이 발생한다면 단기 자금시장의 유동성이나 금융기관의 자금조달 상황을 추가적으로 확인할 필요가 있다.

---

# 4. SOFR

## Secured Overnight Financing Rate

SOFR는 미국 국채를 담보로 이루어지는 익일물 (Overnight) Repo 거래를 기반으로 산출되는 금리다.

### 현재 데이터

- SOFR: **3.65%**
- 거래량: **3조 550억 달러**
- 1 Percentile: **3.61%**
- 25 Percentile: **3.63%**
- 75 Percentile: **3.70%**
- 99 Percentile: **3.73%**

금리 분포는 다음과 같다.

| 구간          |  금리 |
|---------------|------:|
| 1 Percentile  | 3.61% |
| 25 Percentile | 3.63% |
| SOFR          | 3.65% |
| 75 Percentile | 3.70% |
| 99 Percentile | 3.73% |

### 해석

실제 미국 국채 담보 Repo 거래가 대체로 **3.6~3.7%대**에 집중되어 있다.

SOFR와 EFFR의 차이도 크지 않다.

- EFFR: 3.63%
- SOFR: 3.65%
- 차이: 0.02%p (2bp)

현재 데이터만 보면 미국 단기 자금시장에서 비정상적인 금리 급등이나 큰 스트레스가 나타나고 있다고 보기는 어렵다.

---

# 5. SOFRAI

## SOFR Averages & Index

SOFRAI는 현재 하루의 SOFR만 보여주는 것이 아니라 SOFR의 기간별 평균과 누적 복리 성과를 보여준다.

### 현재 데이터

| 지표       |         값 |
|------------|-----------:|
| 30일 평균  |   3.62347% |
| 90일 평균  |   3.62810% |
| 180일 평균 |   3.66300% |
| SOFR Index | 1.25388891 |

현재 SOFR는 **3.65%**이다.

따라서 현재 SOFR와 기간별 평균의 차이가 크지 않은 상태다.

### SOFR Index

`index = 1.25388891`은 **금리가 1.25388891%라는 의미가 아니다.**

SOFR Index는 특정 기준일부터 매일 SOFR 금리를 복리로 누적한 값을 나타내는 지수다.

즉 장기간 SOFR에 따라 이자가 누적되었을 때의 복리 성과를 계산하는 데 사용할 수 있다.

---

# 6. TGCR / BGCR / SOFR

세 지표는 모두 미국 국채를 담보로 하는 Repo 시장과 관련되어 있다.

대략적으로 시장의 포함 범위가 다음과 같이 넓어진다고 이해할 수 있다.

TGCR ↓ BGCR ↓ SOFR

### 현재 금리

| 지표 |  금리 |
|------|------:|
| TGCR | 3.63% |
| BGCR | 3.63% |
| SOFR | 3.65% |

### 거래량

| 지표 |  거래량 |
|------|--------:|
| TGCR | $1.208T |
| BGCR | $1.230T |
| SOFR | $3.055T |

SOFR가 약 **3조 달러** 규모의 거래를 기반으로 계산되고 있어 매우 큰 규모의 Repo 시장을 반영한다.

---

# 7. Percentile 값

API에는 다음과 같은 값들이 존재한다.

- percentPercentile1
- percentPercentile25
- percentPercentile75
- percentPercentile99

이 값들은 실제 거래금리의 분포를 파악하는 데 사용한다.

예를 들어 현재 SOFR는 다음과 같다.

| Percentile |  금리 |
|------------|------:|
| 1%         | 3.61% |
| 25%        | 3.63% |
| 75%        | 3.70% |
| 99%        | 3.73% |

단순히 대표금리인 `percentRate`만 보는 것보다 실제 거래금리가 얼마나 넓게 분산되어 있는지 확인할 수 있다.

금리 분포가 지나치게 넓어진다면 Repo 시장의 자금조달 환경이나 유동성에 이상이 발생했는지 추가적으로 확인할 수 있다.

현재는 **3.61~3.73%** 수준으로 비교적 좁은 범위에 형성되어 있다.

---

# 8. 각 JSON 필드 의미

| Key                 | 의미                                           |
|---------------------|------------------------------------------------|
| effectiveDate       | 해당 금리의 기준일                             |
| type                | 기준금리 종류                                  |
| percentRate         | 해당 기준금리                                  |
| percentPercentile1  | 거래량 기준 하위 1% 지점의 금리                |
| percentPercentile25 | 거래량 기준 25% 지점의 금리                    |
| percentPercentile75 | 거래량 기준 75% 지점의 금리                    |
| percentPercentile99 | 거래량 기준 99% 지점의 금리                    |
| volumeInBillions    | 해당 금리 산출에 사용된 거래량(십억 달러 단위) |
| targetRateFrom      | 연준 목표금리 하단                             |
| targetRateTo        | 연준 목표금리 상단                             |
| average30day        | SOFR 30일 평균                                 |
| average90day        | SOFR 90일 평균                                 |
| average180day       | SOFR 180일 평균                                |
| index               | SOFR 누적 복리 지수                            |
| revisionIndicator   | 데이터 수정 여부 표시                          |

---

# 9. 현재 시장 상태 요약

현재 미국 단기 자금시장의 금리는 전반적으로 **3.6%대에서 안정적으로 형성**되어 있다.

EFFR는 **3.63%**로 연준 목표금리 범위인 **3.50~3.75%의 중앙**에 위치한다.

SOFR 역시 **3.65%**로 EFFR와 차이가 2bp에 불과하다.

SOFR 거래금리의 1~99 Percentile도 **3.61~3.73%**로 비교적 좁은 범위에 형성되어 있다.

따라서 해당 데이터만 기준으로 판단하면 미국 단기 자금시장에 특별히 강한 유동성 스트레스가 나타나고 있다고 보기는 어렵다.

---

# 10. 시장 분석 시 중요도

시장 분석 목적으로 사용할 경우 다음 지표들을 우선적으로 확인할 수 있다.

### EFFR

연준의 정책금리가 실제 금융시장에 정상적으로 전달되고 있는지 확인한다.

### SOFR

미국 국채 담보 Repo 시장의 실제 자금조달 비용과 단기 유동성 상태를 확인한다.

### SOFR - EFFR Spread

SOFR와 EFFR 사이의 차이를 추적한다.

현재:

SOFR 3.65% - EFFR 3.63% = +0.02%p (+2bp)

평소보다 스프레드가 크게 확대되는 경우 Repo 시장의 자금조달 여건 변화를 확인할 필요가 있다.

### SOFR Percentile Spread

SOFR의 99 Percentile과 1 Percentile의 차이를 추적한다.

현재:

3.73% - 3.61% = 0.12%p (12bp)

이 값이 평소보다 크게 확대되면 Repo 시장 내부의 금리 분산이 커지고 있다는 의미가 될 수 있다.

### SOFR 30 / 90 / 180일 평균

현재 SOFR와 과거 평균을 비교해 단기금리의 방향성을 확인할 수 있다.

현재:

- SOFR: 3.65%
- 30일 평균: 3.62347%
- 90일 평균: 3.62810%
- 180일 평균: 3.66300%