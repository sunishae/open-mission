package competition.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Player 도메인 모델 테스트")
class PlayerTest {

    private static final long INITIAL_BALANCE = 1_000_000L;
    private static final long ASSET_PRICE = 1000L;
    private static final long INVESTMENT_AMOUNT = 100_000L;

    // --- 초기화 및 상태 확인 테스트 ---

    @Test
    @DisplayName("플레이어는 초기 자본금과 이름으로 정확히 초기화되어야 한다.")
    void player_shouldInitializeWithCorrectBalance() {
        // given
        String name = "Tester";

        // when
        Player player = new Player(name);

        // then
        assertThat(player.getName()).isEqualTo(name);
        assertThat(player.getBalance()).isEqualTo(INITIAL_BALANCE);
        assertThat(player.getHoldings()).isEqualTo(0);
    }

    // --- 매수 (Buy) 로직 테스트 ---

    @Test
    @DisplayName("매수 시 잔액이 감소하고 보유 자산이 증가해야 한다.")
    void buyAsset_shouldDecreaseBalanceAndIncreaseHoldings() {
        // given
        Player player = new Player("Test");
        long amount = 100_000L; // 10만원 투자
        long price = 1000L; // 1000원 단가

        // when
        player.buyAsset(amount, price);

        // then
        // 잔액: 1,000,000 - 100,000 = 900,000
        assertThat(player.getBalance()).isEqualTo(900_000L);
        // 보유량: 100,000 / 1000 = 100
        assertThat(player.getHoldings()).isEqualTo(100L);
    }

    @Test
    @DisplayName("투자 금액이 잔액보다 많으면 예외가 발생해야 한다.")
    void buyAsset_WhenAmountExceedsBalance_ThrowsException() {
        // given
        Player player = new Player("Test");
        long excessiveAmount = 1_000_001L; // 100만원 초과

        // when & then
        assertThatThrownBy(() -> player.buyAsset(excessiveAmount, ASSET_PRICE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR] 잔액이 부족합니다.");
    }

    // --- 매도 (Sell) 로직 테스트 ---

    @Test
    @DisplayName("매도 시 잔액이 증가하고 보유 자산이 감소해야 한다.")
    void sellAsset_shouldIncreaseBalanceAndDecreaseHoldings() {
        // given
        Player player = new Player("Test");
        // 1. 초기 매수 (100개 보유)
        player.buyAsset(INVESTMENT_AMOUNT, ASSET_PRICE); // 잔액 900,000, 보유량 100

        // when
        long sellAmount = 50_000L; // 5만원 매도
        player.sellAsset(sellAmount, ASSET_PRICE);

        // then
        // 매도 수량: 50,000 / 1000 = 50개
        // 잔액: 900,000 + 50,000 = 950,000
        assertThat(player.getBalance()).isEqualTo(950_000L);
        // 보유량: 100 - 50 = 50
        assertThat(player.getHoldings()).isEqualTo(50L);
    }

    @Test
    @DisplayName("매도할 수량이 보유량보다 많으면 예외가 발생해야 한다.")
    void sellAsset_WhenAmountExceedsHoldings_ThrowsException() {
        // given
        Player player = new Player("Test");
        // 1. 초기 매수 (100개 보유)
        player.buyAsset(INVESTMENT_AMOUNT, ASSET_PRICE);

        // when & then
        // 200,000원 매도 시도 (200개), 보유량은 100개
        assertThatThrownBy(() -> player.sellAsset(200_000L, ASSET_PRICE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR] 보유 자산이 부족합니다.");
    }

    // --- 수익률 계산 테스트 ---

    @Test
    @DisplayName("수익률은 평가 가치 / 초기 자본금 기준으로 정확히 계산되어야 한다.")
    void calculateProfitRate_shouldCalculateCorrectPercentage() {
        // given
        Player player = new Player("Test");
        // 1. 초기 매수: 50만원 투자 (500개 보유)
        player.buyAsset(500_000L, ASSET_PRICE); // 잔액 500,000, 보유량 500

        // when
        // 시장 가격이 1200원으로 20% 상승 가정
        long finalPrice = 1200L;
        // 최종 가치: 500,000 (잔액) + 500 * 1200 (보유자산) = 500,000 + 600,000 = 1,100,000
        // 수익률: (1,100,000 - 1,000,000) / 1,000,000 * 100 = 10%
        double profitRate = player.calculateProfitRate(finalPrice);

        // then
        assertThat(profitRate).isEqualTo(10.0);
    }
}
