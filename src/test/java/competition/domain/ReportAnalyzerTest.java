package competition.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@DisplayName("ReportAnalyzer 보고서 분석 테스트")
class ReportAnalyzerTest {

    private final ReportAnalyzer analyzer = new ReportAnalyzer();
    private static final long INITIAL_VALUE = 100_000L;

    // --- 1. 최종 수익률 계산 테스트 ---

    @Test
    @DisplayName("수익이 발생했을 때 최종 수익률을 정확히 계산해야 한다.")
    void calculateFinalReturn_ShouldCalculateProfit() {
        // given: 초기 10만원 -> 최종 12만원 (수익 20%)
        List<Long> history = Arrays.asList(INITIAL_VALUE, 110_000L, 120_000L);

        // when
        double result = analyzer.calculateFinalReturn(history);

        // then
        assertThat(result).isEqualTo(20.0);
    }

    @Test
    @DisplayName("손실이 발생했을 때 최종 수익률(음수)을 정확히 계산해야 한다.")
    void calculateFinalReturn_ShouldCalculateLoss() {
        // given: 초기 10만원 -> 최종 8만원 (손실 -20%)
        List<Long> history = Arrays.asList(INITIAL_VALUE, 90_000L, 80_000L);

        // when
        double result = analyzer.calculateFinalReturn(history);

        // then
        assertThat(result).isEqualTo(-20.0);
    }

    @Test
    @DisplayName("기록이 부족하거나 초기 가치가 0일 때 수익률은 0을 반환해야 한다.")
    void calculateFinalReturn_EdgeCases() {
        // given: 기록 부족
        double resultInsufficient = analyzer.calculateFinalReturn(Collections.singletonList(1000L));
        // given: 초기 가치 0 (방어 로직 테스트)
        double resultZeroInitial = analyzer.calculateFinalReturn(Arrays.asList(0L, 1000L));

        // then
        assertAll(
                () -> assertThat(resultInsufficient).isEqualTo(0.0),
                () -> assertThat(resultZeroInitial).isEqualTo(0.0)
        );
    }

    // --- 2. 최대 손실률 (MDD) 계산 테스트 ---

    @Test
    @DisplayName("최대 손실률(MDD)을 정확히 계산해야 한다.")
    void calculateMaxDrawdown_ShouldCalculateMDDCorrectly() {
        // given: 최고점(200) -> 최저점(100)
        // MDD = (200 - 100) / 200 * 100 = 50%
        List<Long> history = Arrays.asList(100L, 200L, 150L, 100L, 180L);

        // when
        double result = analyzer.calculateMaxDrawdown(history);

        // then
        assertThat(result).isEqualTo(50.0);
    }

    @Test
    @DisplayName("MDD 계산 시 계속 상승하는 경우 MDD는 0을 반환해야 한다.")
    void calculateMaxDrawdown_WhenAlwaysIncreasing_ReturnsZero() {
        // given: 계속 상승
        List<Long> history = Arrays.asList(100L, 120L, 150L, 200L);

        // when
        double result = analyzer.calculateMaxDrawdown(history);

        // then
        assertThat(result).isEqualTo(0.0);
    }

    @Test
    @DisplayName("MDD 계산 시 빈 리스트는 0을 반환해야 한다.")
    void calculateMaxDrawdown_WhenEmptyHistory_ReturnsZero() {
        // given: 빈 리스트
        List<Long> history = Collections.emptyList();

        // when
        double result = analyzer.calculateMaxDrawdown(history);

        // then
        assertThat(result).isEqualTo(0.0);
    }
}