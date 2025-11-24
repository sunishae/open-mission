package competition.domain;

import camp.nextstep.edu.missionutils.Randoms;

public class Market {
    private long assetPrice; // 단일 자산의 현재 가격
    private static final long INITIAL_PRICE = 1000L;

    public Market() {
        this.assetPrice = INITIAL_PRICE;
    }

    private Market(long price) {
        this.assetPrice = price;
    }

    public long updateDailyPrice() {
        double changeRate = generateRandomChangeRate();
        this.assetPrice = applyChangeRate(changeRate, this.assetPrice);
        return this.assetPrice;
    }

    // 일일 변동률 생성 로직 분리 (+- 1% ~ 10%)
    private double generateRandomChangeRate() {
        // 1% ~ 10% 사이의 변동률 결정
        int randomPercent = Randoms.pickNumberInRange(1, 10);
        // 0이면 -1, 1이면 +1 (부호 결정)
        int randomSign = Randoms.pickNumberInRange(0, 1) * 2 - 1;

        return (double) randomPercent / 100.0 * randomSign;
    }

    // 가격 변동 적용 로직 분리
    private long applyChangeRate(double changeRate, long currentPrice) {
        long newPrice = Math.round(currentPrice * (1.0 + changeRate));

        if (newPrice < 1) {
            return 1;
        }
        return newPrice;
    }

    public long getAssetPrice() { return assetPrice; }
}
