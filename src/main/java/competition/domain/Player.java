package competition.domain;

// 플레이어 모델. 잔액, 보유 자산, 수익률을 관리
public class Player {
    private final String name;
    private long balance; // 현재 현금 잔액
    private long holdings; // 보유 자산 수량 (단일 자산으로 가정)
    private final double initialInvestment; // 초기 투자금 (수익률 계산 기준)

    private static final long INITIAL_BALANCE = 1_000_000L;
    private static final String ERROR_INSUFFICIENT_FUNDS = "[ERROR] 잔액이 부족합니다.";
    private static final String ERROR_INSUFFICIENT_HOLDINGS = "[ERROR] 보유 자산이 부족합니다.";

    public Player(String name) {
        this.name = name;
        this.balance = INITIAL_BALANCE;
        this.initialInvestment = INITIAL_BALANCE;
        this.holdings = 0;
    }

    public double calculateProfitRate(long assetPrice) {
        long totalValue = balance + (holdings * assetPrice);
        return ((double) (totalValue - INITIAL_BALANCE) / INITIAL_BALANCE) * 100.0;
    }

    // 잔액 검사 및 매수 실행
    public void buyAsset(long amount, long assetPrice) {
        if (amount > balance) {
            throw new IllegalArgumentException(ERROR_INSUFFICIENT_FUNDS);
        }

        long purchasedQuantity = amount / assetPrice;
        long cost = purchasedQuantity * assetPrice;

        this.balance -= cost;
        this.holdings += purchasedQuantity;
    }

    // 보유량 검사 및 매도 실행
    public void sellAsset(long amount, long assetPrice) {
        long soldQuantity = amount / assetPrice;
        if (soldQuantity > holdings) {
            throw new IllegalArgumentException(ERROR_INSUFFICIENT_HOLDINGS);
        }
        long revenue = soldQuantity * assetPrice;

        this.balance += revenue;
        this.holdings -= soldQuantity;
    }

    public String getName() { return name; }
    public long getBalance() { return balance; }
    public long getHoldings() { return holdings; }
    public long getTotalValue(long assetPrice) { return balance + (holdings * assetPrice); }
}
