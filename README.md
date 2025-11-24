# open-mission

---

![Generic badge](https://img.shields.io/badge/precourse-open_mission-green.svg)

> 우아한테크코스 백엔드 8기 4-5주차, 오픈 미션 문자열 경쟁 투자 시뮬레이션을 구현한 저장소입니다.



# 📈 30일 경쟁 투자 시뮬레이션 (30-Day Competitive Investment)

> "당신의 투자 감각을 증명하라! 30일간 펼쳐지는 5인의 수익률 전쟁"
>

본 프로젝트는 우아한테크코스 프리코스 기간 동안 학습한 **객체 지향 설계(OOP), TDD, 문자열 파싱, 예외 처리** 기술을 종합하여 구현한 **Java 콘솔 기반 투자 시뮬레이션 게임**입니다.

## 📖 게임 소개

사용자는 4명의 가상 플레이어(Alpha, Beta, Gamma, Delta)와 함께 30일 동안 가상의 자산 시장에서 투자를 진행합니다. 매일 급변하는 시장 가격 속에서 최적의 매수/매도 타이밍을 판단하여, 30일 후 가장 높은 수익률을 달성하는 것이 목표입니다.

### 🎮 게임 규칙

1. **참여자:** 사용자 1명 vs 가상 플레이어 4명 (총 5명)
2. **초기 자본:** 모든 플레이어는 **1,000,000원**의 현금을 가지고 시작합니다.
3. **시장 환경:**
    - 단일 가상 자산(Market Index)을 거래합니다.
    - 시장의 가격은 매일 **10% ~ +10%** 사이에서 무작위로 변동합니다.
4. **진행 방식 (30일 루프):**
    - **Day 1 ~ Day 30:** 매일 아침 시장 가격이 변동됩니다.
    - 사용자는 **매수(1) / 매도(2) / 관망(3)** 중 하나의 행동을 선택합니다.
    - 4명의 가상 플레이어는 독자적인 알고리즘에 의해 무작위로 행동을 결정합니다.
5. **승리 조건:** 30일 종료 후, 최종 수익률(%)이 가장 높은 플레이어가 우승합니다.

---

## 기능 구현 목록(ToDo List)

- **MainController (컨트롤러)**
    - [x]  **run()**: 시뮬레이션 전체 흐름 제어 및 최종 예외 처리
        - **플레이어 설정**: 사용자(USER) 및 가상 플레이어 4명 생성.
        - **시뮬레이션 실행**: `SimulationManager.runSimulation()`을 호출하여 30일간의 경쟁 진행.
        - **예외 처리**: `try-catch`를 통해 최상위 레벨에서 `IllegalArgumentException`을 포착하고 에러 메시지 출력.
- **InputView (입력)**
    - [x]  **readUserAction()**: "행동을 선택하세요: 1.매수 2.매도 3.관망" 출력 후 행동 입력받아 반환.
        - **유효성 검사**: 1, 2, 3 이외의 값 입력 시 `IllegalArgumentException` 발생 및 재입력.
    - [x]  **readInvestmentAmount()**: "투자 금액을 입력하세요" 출력 후 금액 입력받아 반환.
        - **유효성 검사**: 정수가 아니거나 0 이하의 값 입력 시 `IllegalArgumentException` 발생 및 재입력.
- **OutputView (출력)**
    - [x]  **printDailyReport(int day, long price, List<Player> players)**:
        - "DAY N / 30 | 현재 시장 가격: N원" 헤더 출력.
        - 각 플레이어의 잔액, 보유 자산, 현재 수익률을 계산하여 출력.
    - [x]  **printFinalRanking(List<Player> players, long finalPrice)**:
        - "30일 최종 순위 보고서" 헤더 출력.
        - 플레이어들을 **최종 수익률 내림차순**으로 정렬.
        - 1위부터 5위까지 순위, 이름, 최종 평가 자산, 수익률을 형식에 맞춰 출력.
    - [x]  **printErrorMessage(String message)**: 예외 발생 시 "[ERROR]" 메시지 출력.
- **Player (모델 - 플레이어)**
    - 속성: `name` (String), `balance` (long), `holdings` (long), `initialInvestment` (double)
    - [x]  **Player(String name)**: 초기 자본금 1,000,000원으로 플레이어 초기화.
    - [x]  **buyAsset(long amount, long assetPrice)**: 지정된 금액만큼 자산 매수.
        - **잔액 검사**: 잔액 부족 시 `IllegalArgumentException`.
    - [x]  **sellAsset(long amount, long assetPrice)**: 지정된 금액만큼 자산 매도.
        - **보유량 검사**: 보유 자산 부족 시 `IllegalArgumentException`.
    - [x]  **calculateProfitRate(long assetPrice)**: 현재가 기준 평가액과 초기 자본금을 비교하여 수익률(%) 계산 후 반환.
- **Market (모델 - 시장 환경)**
    - 속성: `assetPrice` (long)
    - [x]  **updateDailyPrice()**:
        - 전일 대비 **10% ~ +10%** 사이의 무작위 등락률 적용.
        - 가격이 1원 미만으로 떨어지지 않도록 보정 후 현재가 업데이트.
    - [x]  **getAssetPrice()**: 현재 시장 가격 반환.
- **ActionDecider (서비스 - 가상 플레이어 행동)**
    - [x]  **decideVirtualAction()**:
        - 0~9 사이의 난수를 생성하여 행동(BUY, SELL, HOLD) 결정.
        - 매수(0~3), 매도(4~7), 관망(8~9) 확률 적용.
    - [x]  **executeVirtualAction(Player player, Action action, long assetPrice)**:
        - 결정된 행동에 따라 플레이어의 `buyAsset` 또는 `sellAsset` 실행.
        - 잔액/보유량 부족 예외 발생 시 자동으로 **관망(HOLD)** 처리.
- **SimulationManager (서비스 - 게임 로직)**
    - [x]  **runSimulation(List<Player> players, Market market, InputView inputView, OutputView outputView, ActionDecider decider)**:
        - **30일 루프 실행**: 1일부터 30일까지 반복.
        - **일일 보고**: `OutputView.printDailyReport()` 호출.
        - **사용자 행동**: `InputView`를 통해 입력받은 행동 실행.
        - **가상 플레이어 행동**: `ActionDecider`를 통해 나머지 4명의 행동 실행.
        - **시장 변동**: `Market.updateDailyPrice()`로 다음날 가격 결정.
        - **최종 결과**: 루프 종료 후 `OutputView.printFinalRanking()` 호출.


---

## 📁 미션 최종 파일 구조

```
src
├── main
│   └── java
│       └── competition
│           ├── Application.java              // 실행 진입점 및 객체 조립 (Composition Root)
│           ├── controller
│           │   └── MainController.java       // 30일 시뮬레이션 흐름 제어 및 최종 예외 처리
│           ├── domain
│           │   ├── Player.java               // 플레이어 상태 모델 (잔액, 보유 자산)
│           │   ├──  Market.java              // 시장 변동성 모델 (현재 가격 및 변동 로직)
│           │   ├── SimulationManager.java    // 30일 루프 실행 및 상태 업데이트 흐름 관리
│           │   ├──  ReportAnalyzer.java      // 최종 순위 및 수익률 보고서 데이터 분석
│           │   └── ActionDecider.java        // 가상 플레이어 행동 결정 로직 및 실행 유틸리티
│           └── view
│               ├── InputView.java            // 사용자 입력(행동, 금액) 담당 및 재입력 루프 관리
│               └── OutputView.java           // 결과 및 통계 출력 포맷팅
└── test
    └── java
        └── competition
            └── domain
                ├── PlayerTest.java
                ├──  MarketTest.java
                ├── SimulationManagerTest.java
                ├── ReportAnalyzerTest.java
                └── ActionDeciderTest.java
```