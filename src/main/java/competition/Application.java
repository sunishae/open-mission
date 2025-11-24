package competition;

import competition.controller.MainController;
import competition.domain.ActionDecider;
import competition.domain.Market;
import competition.domain.SimulationManager;
import competition.view.InputView;
import competition.view.OutputView;

public class Application {
    public static void main(String[] args) {

        // 1. Domain Service/Model 객체 생성
        Market market = new Market();
        ActionDecider decider = new ActionDecider();
        SimulationManager manager = new SimulationManager();

        // 2. View 객체 생성
        InputView inputView = new InputView();
        OutputView outputView = new OutputView();

        // 3. Controller 조립
        MainController mainController = new MainController(
                inputView,
                outputView,
                manager,
                market,
                decider
        );

        // 4. 애플리케이션 실행
        mainController.run();
    }
}