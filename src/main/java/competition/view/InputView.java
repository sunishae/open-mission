package competition.view;

import camp.nextstep.edu.missionutils.Console;
import competition.domain.ActionDecider.Action;

public class InputView {

    private static final String ACTION_PROMPT = "행동을 선택하세요: 1.매수 2.매도 3.관망";
    private static final String AMOUNT_PROMPT = "투자 금액을 입력하세요 (정수):";
    private static final String ERROR_INVALID_ACTION = "[ERROR] 올바른 행동 번호(1, 2, 3)를 입력해주세요.";
    private static final String ERROR_INVALID_AMOUNT_NEGATIVE = "[ERROR] 투자 금액은 1 이상의 정수여야 합니다.";
    private static final String ERROR_INVALID_AMOUNT_FORMAT = "[ERROR] 유효한 정수 금액을 입력해주세요.";

    // 행동 번호 상수
    private static final String ACTION_BUY_CODE = "1";
    private static final String ACTION_SELL_CODE = "2";
    private static final String ACTION_HOLD_CODE = "3";
    private static final long MINIMUM_INVESTMENT_AMOUNT = 1L;


    public Action readUserAction() {
        while (true) {
            System.out.println(ACTION_PROMPT);
            String input = Console.readLine().trim();
            try {
                return parseAction(input);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private Action parseAction(String input) {
        if (ACTION_BUY_CODE.equals(input)) {
            return Action.BUY;
        }
        if (ACTION_SELL_CODE.equals(input)) {
            return Action.SELL;
        }
        if (ACTION_HOLD_CODE.equals(input)) {
            return Action.HOLD;
        }
        throw new IllegalArgumentException(ERROR_INVALID_ACTION);
    }

    public long readInvestmentAmount() {
        while (true) {
            System.out.println(AMOUNT_PROMPT);
            String input = Console.readLine().trim();
            try {
                return parseAndValidateAmount(input);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private long parseAndValidateAmount(String input) {
        try {
            long amount = Long.parseLong(input);
            if (amount < MINIMUM_INVESTMENT_AMOUNT) {
                throw new IllegalArgumentException(ERROR_INVALID_AMOUNT_NEGATIVE);
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(ERROR_INVALID_AMOUNT_FORMAT);
        }
    }
}