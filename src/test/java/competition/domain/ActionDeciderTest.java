package competition.domain;

import competition.domain.ActionDecider.Action;
import camp.nextstep.edu.missionutils.test.NsTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static camp.nextstep.edu.missionutils.test.Assertions.assertRandomNumberInRangeTest;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ActionDecider 가상 플레이어 행동 테스트")
class ActionDeciderTest extends NsTest {

    private final ActionDecider decider = new ActionDecider();
    private static final long ASSET_PRICE = 1000L;
    private static final long VIRTUAL_INVESTMENT_AMOUNT = 100_000L;

    @Test
    @DisplayName("BUY 실행 시 잔액이 충분하면 자산을 매수해야 한다.")
    void executeVirtualAction_WhenBuy_AndFundsAreSufficient_ShouldBuy() {
        // given: 잔액 100만, 매수 금액 10만, 가격 1000원 -> 100개 매수
        Player player = new Player("Virtual");

        // when
        decider.executeVirtualAction(player, Action.BUY, ASSET_PRICE);

        // then
        assertThat(player.getBalance()).isEqualTo(900_000L);
        assertThat(player.getHoldings()).isEqualTo(100L);
    }

    @Test
    @DisplayName("BUY 실행 시 잔액 부족 예외는 내부적으로 처리(관망)되어야 한다.")
    void executeVirtualAction_WhenBuy_AndFundsAreInsufficient_ShouldHold() {
        // given
        Player player = new Player("Virtual");

        // 1. 잔액을 1원으로 소진 (999,999원 사용, 보유량 999개)
        long amountToSpend = player.getBalance() - 1L;
        player.buyAsset(amountToSpend, ASSET_PRICE);

        // 초기 상태 저장: 잔액 1원, 보유량 999개
        long expectedBalance = player.getBalance();
        long expectedHoldings = player.getHoldings();

        // when
        // 100,000원 매수 시도 (실패해야 함)
        decider.executeVirtualAction(player, Action.BUY, ASSET_PRICE);

        // then
        // 매수 시도 전과 잔액/보유량이 정확히 유지되었는지 확인 (관망 처리 성공)
        assertThat(player.getBalance()).as("잔액은 1원으로 유지되어야 함").isEqualTo(expectedBalance);
        assertThat(player.getHoldings()).as("보유량은 999개로 유지되어야 함").isEqualTo(expectedHoldings);
    }

    @Override
    public void runMain() {
    }
}
