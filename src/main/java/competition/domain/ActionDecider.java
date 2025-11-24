package competition.domain;

import camp.nextstep.edu.missionutils.Randoms;

// 가상 플레이어의 무작위 행동 결정 로직
public class ActionDecider {

    public enum Action { BUY, SELL, HOLD }

    private static final int BUY_THRESHOLD = 3; // 0-3: BUY
    private static final int SELL_THRESHOLD = 7; // 4-7: SELL, 8-9: HOLD
    private static final long VIRTUAL_INVESTMENT_AMOUNT = 100_000L; // 가상 플레이어 투자/매도 금액

    public Action decideVirtualAction() {
        int randomNumber = Randoms.pickNumberInRange(0, 9);

        if (randomNumber <= BUY_THRESHOLD) {
            return Action.BUY;
        }
        if (randomNumber <= SELL_THRESHOLD) {
            return Action.SELL;
        }
        return Action.HOLD;
    }

    public void executeVirtualAction(Player player, Action action, long assetPrice) {
        if (action == Action.BUY) {
            tryBuy(player, assetPrice);
            return;
        }
        if (action == Action.SELL) {
            trySell(player, assetPrice);
            return;
        }
    }

    // 예외 없이 매수를 시도하는 로직 분리 (잔액 부족 시 관망으로 전환)
    private void tryBuy(Player player, long assetPrice) {
        try {
            player.buyAsset(VIRTUAL_INVESTMENT_AMOUNT, assetPrice);
        } catch (IllegalArgumentException e) {
            // 잔액 부족 시 조용히 관망
        }
    }

    // 예외 없이 매도를 시도하는 로직 분리 (보유량 부족 시 관망으로 전환)
    private void trySell(Player player, long assetPrice) {
        try {
            player.sellAsset(VIRTUAL_INVESTMENT_AMOUNT, assetPrice);
        } catch (IllegalArgumentException e) {
            // 보유량 부족 시 조용히 관망
        }
    }
}