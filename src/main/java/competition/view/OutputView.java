package competition.view;

import competition.domain.Player;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class OutputView {

    private static final String DIVIDER = "--------------------------------------";
    private static final String DAILY_REPORT_HEADER = "\n=== DAY %d / 30 | 현재 시장 가격: %,d원 ===\n";
    private static final String PLAYER_STATUS = "%s | 잔액: %,d원 | 보유 자산: %d개 | 수익률: %.2f%%";
    private static final String FINAL_RANKING_HEADER = "\n--- 30일 최종 순위 보고서 ---";
    private static final String RANKING_ITEM = "%d위: %s (최종 가치: %,d원 / 수익률: %.2f%%)";


    public void printDailyReport(int day, long price, List<Player> players) {
        System.out.println(String.format(DAILY_REPORT_HEADER, day, price));
        for (Player player : players) {
            printPlayerStatus(player, price);
        }
        System.out.println(DIVIDER);
    }

    private void printPlayerStatus(Player player, long price) {
        double profitRate = player.calculateProfitRate(price);
        System.out.println(String.format(PLAYER_STATUS, player.getName(), player.getBalance(), player.getHoldings(), profitRate));
    }

    public void printFinalRanking(List<Player> players, long finalPrice) {
        List<Player> rankedPlayers = sortPlayersByProfitRate(players, finalPrice);

        System.out.println(FINAL_RANKING_HEADER);
        for (int i = 0; i < rankedPlayers.size(); i++) {
            Player player = rankedPlayers.get(i);
            long totalValue = player.getTotalValue(finalPrice);
            double profitRate = player.calculateProfitRate(finalPrice);

            System.out.println(String.format(RANKING_ITEM, i + 1, player.getName(), totalValue, profitRate));
        }
    }

    private List<Player> sortPlayersByProfitRate(List<Player> players, long finalPrice) {
        return players.stream()
                // p2 (뒤)와 p1 (앞)의 수익률을 비교하여 p2가 크면 양수(+)를 반환 (내림차순)
                .sorted((p1, p2) -> Double.compare(
                        p2.calculateProfitRate(finalPrice),
                        p1.calculateProfitRate(finalPrice)
                ))
                .collect(Collectors.toList());
    }

    public void printErrorMessage(String message) {
        System.out.println(message);
    }
}