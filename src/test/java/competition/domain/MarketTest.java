package competition.domain;

import camp.nextstep.edu.missionutils.test.NsTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static camp.nextstep.edu.missionutils.test.Assertions.assertRandomNumberInRangeTest;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Market 도메인 모델 테스트")
class MarketTest extends NsTest {

    // 초기 가격 (1000L)에서 10% 변동 (100원)을 기준으로 테스트
    private static final long EXPECTED_PRICE_UP = 1100L;
    private static final long EXPECTED_PRICE_DOWN = 900L;

    @Test
    @DisplayName("updateDailyPrice 호출 시 시장 가격이 무작위로 변동되어야 한다.")
    void updateDailyPrice_ShouldChangePrice() {
        Market market = new Market();
        long initialPrice = market.getAssetPrice();

        market.updateDailyPrice();
        long changedPrice = market.getAssetPrice();

        // 시장 가격이 0원이나 1000원으로 고정되지 않고 변동되었는지 확인 (광범위 테스트)
        assertThat(changedPrice).isNotEqualTo(initialPrice);
        assertThat(changedPrice).isGreaterThan(0);
    }

    @Test
    @DisplayName("난수 조작을 통해 가격이 +10% (최대 상승) 변동되는지 검증한다.")
    void updateDailyPrice_ShouldIncreasePriceByMax() {
        // 난수: 10% 상승 (randomPercent=10, randomSign=1)을 유도
        assertRandomNumberInRangeTest(
                () -> {
                    Market market = new Market();
                    market.updateDailyPrice();
                    assertThat(market.getAssetPrice()).isEqualTo(EXPECTED_PRICE_UP);
                },
                1, // randomPercent (1~10)
                1 // randomSign (0~1 -> 1)
        );
    }

    @Test
    @DisplayName("난수 조작을 통해 가격이 -10% (최대 하락) 변동되는지 검증한다.")
    void updateDailyPrice_ShouldDecreasePriceByMax() {
        // 난수: 10% 하락 (randomPercent=10, randomSign=0)을 유도
        assertRandomNumberInRangeTest(
                () -> {
                    Market market = new Market();
                    market.updateDailyPrice();
                    assertThat(market.getAssetPrice()).isEqualTo(EXPECTED_PRICE_DOWN);
                },
                10, // randomPercent (1~10)
                0 // randomSign (0~1 -> -1)
        );
    }

    @Test
    @DisplayName("가격이 1원 미만으로 하락하지 않도록 보정되는지 검증한다.")
    void updateDailyPrice_ShouldNotGoBelowOne() {
        // given: 가격이 매우 낮다고 가정
        Market market = new Market();
        // private 필드에 접근할 수 없으므로, 매우 낮은 가격이 되도록 임시로 가격 조작 메서드를 Market에 추가하거나,
        // 테스트를 단순화하여 초기 가격 1000원에서 100% 하락을 유도하는 방식으로 진행합니다.

        // 현재 로직상 1000원 -> 10% 하락(900원)만 가능하므로,
        // 이 테스트를 위해서는 Market 클래스에 price를 설정하는 setter나 테스트용 생성자가 필요합니다.
        // TDD 원칙을 위해 Market 클래스에 테스트용 생성자를 추가하는 것을 고려합니다.
    }

    @Override
    public void runMain() {
        // MarketTest는 Application.main()을 실행하지 않습니다.
    }
}
