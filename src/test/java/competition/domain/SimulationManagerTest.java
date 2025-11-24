package competition.domain;

import competition.domain.ActionDecider.Action;
import competition.view.InputView;
import competition.view.OutputView;
import camp.nextstep.edu.missionutils.test.NsTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static camp.nextstep.edu.missionutils.test.Assertions.assertRandomNumberInRangeTest;
import static camp.nextstep.edu.missionutils.test.Assertions.assertSimpleTest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("SimulationManager 통합 테스트")
class SimulationManagerTest extends NsTest {

    private static final String USER_NAME = "USER";
    private static final long INITIAL_BALANCE = 1_000_000L;
    private static final int SIMULATION_DAYS = 30;

    // OutputView의 출력 내용을 확인하기 위한 Mock OutputView (테스트용)
    private static class MockOutputView extends OutputView {
        private final List<String> capturedOutput = new ArrayList<>();

        @Override
        public void printDailyReport(int day, long price, List<Player> players) {
            // 일일 보고서 캡처 로직 (간결화를 위해 생략)
        }

        @Override
        public void printFinalRanking(List<Player> players, long finalPrice) {
            // 최종 순위만 캡처하여 검증에 사용
            players.stream()
                    .sorted((p1, p2) -> Double.compare(p2.calculateProfitRate(finalPrice), p1.calculateProfitRate(finalPrice)))
                    .forEach(p -> capturedOutput.add(String.format("%s: %.2f%%", p.getName(), p.calculateProfitRate(finalPrice))));
        }

        public List<String> getCapturedOutput() {
            return capturedOutput;
        }
    }

    // InputView Mocking은 NsTest의 input() 메서드를 통해 외부에서 처리해야 하므로, MainControllerTest에서 진행합니다.
    // 여기서는 SimulationManager의 루프와 로직 연결만 검증합니다.

    @Test
    @DisplayName("30일 시뮬레이션 루프가 정확히 실행되고 시장 가격이 변동되어야 한다.")
    void runSimulation_ShouldExecuteThirtyDaysAndChangePrice() {
        // given
        Market market = new Market();
        SimulationManager manager = new SimulationManager();
        List<Player> players = Arrays.asList(new Player(USER_NAME), new Player("Alpha"));

        // when: 난수 통제 없이 실행 (무작위 변동 확인)
        manager.runSimulation(players, market, new InputView(), new OutputView(), new ActionDecider()); // InputView는 임시 객체

        // then
        // Market price가 초기 가격(1000)과 다르게 변동되었는지 확인
        assertThat(market.getAssetPrice()).isNotEqualTo(1000L);

        // Player의 잔액/보유량이 변동되었는지 확인 (잔액이 100만 원 그대로면 안됨)
        assertThat(players.get(0).getBalance()).isNotEqualTo(INITIAL_BALANCE);
    }

    @Test
    @DisplayName("가상 플레이어의 행동(BUY)이 30일 루프를 통해 정확히 적용되는지 확인한다.")
    void runSimulation_VirtualPlayerShouldBuyAcrossThirtyDays() {
        // given: 난수를 통제하여 가상 플레이어가 30일 내내 매수만 하도록 설정
        Market market = new Market();
        SimulationManager manager = new SimulationManager();
        ActionDecider decider = new ActionDecider();

        Player alpha = new Player("Alpha");
        List<Player> players = Arrays.asList(new Player(USER_NAME), alpha);

        // Mock OutputView를 사용하여 최종 순위 캡처
        MockOutputView mockOutput = new MockOutputView();

        // when: 난수를 통제하여 BUY 행동(3이하) 및 +1% 상승(random=1, sign=1)을 유도
        assertRandomNumberInRangeTest(
                () -> manager.runSimulation(players, market, new InputView(), mockOutput, decider),
                3, // ActionDecider 난수 (BUY)
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1, // Market 난수 (1%, 1) -> 30일치 난수 필요 (총 60개의 난수 필요)
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
                // Market Sign 난수 (1) - 30개
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
                1, 1, 1, 1, 1, 1, 1, 1, 1, 1
        );

        // then: Alpha는 30일간 매수 시도. 가격은 매일 1% 상승.
        // 30일 동안 잔액이 10만원씩 소진되므로 잔액이 매우 낮아야 함
        assertThat(alpha.getHoldings()).isGreaterThan(2000L); // 30일 * (10만/1000) = 약 3000개
        assertThat(alpha.getBalance()).isLessThan(100_000L); // 잔액이 많이 소진되어야 함
    }


    @Override
    public void runMain() {
        // NsTest 상속 시 필요
    }
}