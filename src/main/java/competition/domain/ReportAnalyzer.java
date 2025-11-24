package competition.domain;

import java.util.List;

public class ReportAnalyzer {

    public double calculateFinalReturn(List<Long> history) {
        if (history.size() < 2) {
            return 0.0;
        }

        long initialValue = history.get(0);
        long finalValue = history.get(history.size() - 1);

        if (initialValue == 0) {
            return 0.0;
        }

        // 수익률 = (최종 가치 - 초기 가치) / 초기 가치 * 100
        return ((double) (finalValue - initialValue) / initialValue) * 100.0;
    }

    public double calculateMaxDrawdown(List<Long> history) {
        if (history.isEmpty()) {
            return 0.0;
        }

        long peakValue = 0;
        double maxDrawdown = 0.0;

        for (long currentValue : history) {
            peakValue = Math.max(peakValue, currentValue);
            maxDrawdown = calculateDrawdown(currentValue, peakValue, maxDrawdown);
        }

        return maxDrawdown * 100.0;
    }

    // 일별 손실률 계산 및 업데이트 로직 분리
    private double calculateDrawdown(long currentValue, long peakValue, double currentMaxDrawdown) {
        if (peakValue == 0) {
            return currentMaxDrawdown;
        }

        double drawdown = (double) (peakValue - currentValue) / peakValue;
        return Math.max(currentMaxDrawdown, drawdown);
    }
}