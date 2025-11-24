package competition.domain;

import competition.view.InputView;
import competition.view.OutputView;

import java.util.List;
import competition.domain.ActionDecider.Action;
import static competition.domain.ActionDecider.Action.HOLD;

public class SimulationManager {

    private static final int SIMULATION_DAYS = 30;

    public void runSimulation(List<Player> players, Market market, InputView inputView, OutputView outputView, ActionDecider decider) {

        for (int day = 1; day <= SIMULATION_DAYS; day++) {
            outputView.printDailyReport(day, market.getAssetPrice(), players);

            processUserAction(players.get(0), market.getAssetPrice(), inputView);
            processVirtualActions(players.subList(1, players.size()), market.getAssetPrice(), decider);

            market.updateDailyPrice();
        }

        outputView.printFinalRanking(players, market.getAssetPrice());
    }

    private void processUserAction(Player user, long assetPrice, InputView inputView) {
        Action action = inputView.readUserAction(); // BUY, SELL, or HOLD
        if (action == HOLD) {
            return;
        }

        long amount = inputView.readInvestmentAmount();
        executeUserTransaction(user, action, amount, assetPrice);
    }

    private void executeUserTransaction(Player user, Action action, long amount, long assetPrice) {
        try {
            if (action == Action.BUY) {
                user.buyAsset(amount, assetPrice);
                return;
            }
            user.sellAsset(amount, assetPrice);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void processVirtualActions(List<Player> virtualPlayers, long assetPrice, ActionDecider decider) {
        for (Player player : virtualPlayers) {
            Action action = decider.decideVirtualAction();
            decider.executeVirtualAction(player, action, assetPrice);
        }
    }
}