package competition.controller;

import competition.domain.ActionDecider;
import competition.domain.Market;
import competition.domain.Player;
import competition.domain.SimulationManager;
import competition.view.InputView;
import competition.view.OutputView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainController {

    private final InputView inputView;
    private final OutputView outputView;
    private final SimulationManager manager;
    private final Market market;
    private final ActionDecider decider;

    private static final String USER_NAME = "USER";
    private static final List<String> VIRTUAL_NAMES = Arrays.asList("Alpha", "Beta", "Gamma", "Delta");

    public MainController(InputView inputView, OutputView outputView, SimulationManager manager, Market market, ActionDecider decider) {
        this.inputView = inputView;
        this.outputView = outputView;
        this.manager = manager;
        this.market = market;
        this.decider = decider;
    }

    public void run() {
        try {
            startCompetitiveSimulation();
        } catch (IllegalArgumentException e) {
            outputView.printErrorMessage(e.getMessage());
        }
    }

    private void startCompetitiveSimulation() {
        List<Player> players = setupPlayers();

        manager.runSimulation(players, market, inputView, outputView, decider);
    }

    // 플레이어 객체 생성 및 리스트 구성 로직 분리
    private List<Player> setupPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(new Player(USER_NAME)); // 사용자

        for (String name : VIRTUAL_NAMES) {
            players.add(new Player(name));
        }
        return players;
    }
}