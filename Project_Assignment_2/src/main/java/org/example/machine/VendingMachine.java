package org.example.machine;

import org.example.domain.DrinkItem;
import org.example.state.MachineState;
import org.example.thread.CountdownThread;
import org.example.view.InputHandler;

public class VendingMachine {
    private final Inventory inventory;
    private final ChangeCalculator changeCalculator;
    private final MoneyValidator moneyValidator;
    private final InputHandler inputHandler;
    private final MachineState machineState;
    private final CashStorage cashStorage;

    public VendingMachine() {
        this.inventory = new Inventory();
        this.changeCalculator = new ChangeCalculator();
        this.moneyValidator = new MoneyValidator();
        this.inputHandler = new InputHandler();
        this.machineState = new MachineState(60);
        this.cashStorage = new CashStorage();
    }

    public void start() {
        CountdownThread countdownThread = new CountdownThread(machineState);
        countdownThread.start();

        System.out.println("===== 음료수 자판기 이용 시 주의사항 =====");
        System.out.println("60초 동안 입력이 없으면 자판기가 자동 종료됩니다.");
        System.out.println("입력이 들어오면 남은 시간이 다시 60초로 초기화됩니다.");
        System.out.println("관리자 모드로 들어가려면 admin을 입력하세요.");
        System.out.println("이전 화면으로 돌아가려면 exit을 입력하세요.");
        System.out.println("종료하려면 0을 입력하세요.");
        System.out.println("=================================================");

        while (machineState.isRunning()) {
            printMainMenu();

            String input = inputHandler.inputText("선택: ");

            if (!machineState.isRunning()) {
                break;
            }

            machineState.resetRemainingSeconds();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("메인 화면에서는 exit 대신 0을 입력하면 종료됩니다.");
                continue;
            }

            if (input.equals("0")) {
                System.out.println("자판기를 종료합니다.");
                machineState.stop();
                break;
            }

            if (input.equalsIgnoreCase("admin")) {
                runAdminMode();
                continue;
            }

            int selectedNumber = inputHandler.parseInt(input);

            if (selectedNumber == -1) {
                System.out.println("숫자 또는 admin을 입력해주세요.");
                continue;
            }

            if (selectedNumber < 1 || selectedNumber > inventory.size()) {
                System.out.println("잘못된 번호를 입력했습니다.");
                continue;
            }

            buyDrink(selectedNumber);
        }

        inputHandler.close();
        System.out.println("프로그램이 종료되었습니다.");
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("[현재 상태]");
        System.out.println("남은 시간: " + machineState.getRemainingSeconds() + "초");
        System.out.println();

        System.out.println("===== 음료 메뉴 =====");
        inventory.printMenu();
        System.out.println("=================================================");
    }

    private void buyDrink(int selectedNumber) {
        DrinkItem selectedDrink = inventory.getDrink(selectedNumber);

        if (!inventory.hasStock(selectedNumber)) {
            System.out.println(selectedDrink.getName() + "는 현재 품절입니다.");
            return;
        }

        System.out.println();
        System.out.println(selectedDrink.getName() + "를 선택하셨습니다.");
        System.out.println("가격은 " + selectedDrink.getPrice() + "원입니다.");
        System.out.println("구매를 취소하고 이전 화면으로 돌아가려면 exit을 입력하세요.");

        Integer inputMoney = inputIntegerOrExit("투입 금액: ");

        if (!machineState.isRunning()) {
            return;
        }

        if (inputMoney == null) {
            System.out.println("구매를 취소하고 메인 화면으로 돌아갑니다.");
            return;
        }

        if (!moneyValidator.isValidMoneyUnit(inputMoney)) {
            System.out.println("금액은 100원 단위의 양수로 입력해야 합니다.");
            return;
        }

        if (!moneyValidator.isEnoughMoney(inputMoney, selectedDrink.getPrice())) {
            System.out.println("투입 금액이 부족합니다.");
            System.out.println("투입하신 " + inputMoney + "원을 반환합니다.");
            return;
        }

        int change = inputMoney - selectedDrink.getPrice();

        if (!cashStorage.canReturnChange(change)) {
            System.out.println("거스름돈이 부족하여 구매할 수 없습니다.");
            System.out.println("투입하신 " + inputMoney + "원을 반환합니다.");
            return;
        }

        inventory.decreaseStock(selectedNumber);

        cashStorage.addMoneyByAmount(inputMoney);

        System.out.println();
        System.out.println(selectedDrink.getName() + "가 나왔습니다.");

        if (change > 0) {
            int[] returnedCounts = cashStorage.returnChange(change);
            changeCalculator.printChange(change, cashStorage.getUnits(), returnedCounts);
        } else {
            System.out.println("거스름돈은 없습니다.");
        }

        System.out.println();
        System.out.println("이용해 주셔서 감사합니다.");
    }

    private void runAdminMode() {
        System.out.println();
        System.out.println("[관리자 권한을 실행하겠습니다.]");

        while (machineState.isRunning()) {
            printAdminMenu();

            String input = inputHandler.inputText("관리자 메뉴 선택: ");

            if (!machineState.isRunning()) {
                break;
            }

            machineState.resetRemainingSeconds();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("관리자 모드를 종료하고 메인 화면으로 돌아갑니다.");
                break;
            }

            int selectedNumber = inputHandler.parseInt(input);

            if (selectedNumber == -1) {
                System.out.println("숫자만 입력해주세요.");
                continue;
            }

            if (selectedNumber == 0) {
                System.out.println("관리자 모드를 종료합니다.");
                break;
            }

            if (selectedNumber == 1) {
                inventory.printStock();
                restockDrink();
                continue;
            }

            if (selectedNumber == 2) {
                cashStorage.printCashStatus();
                refillCash();
                continue;
            }

            System.out.println("잘못된 관리자 메뉴 번호입니다.");
        }
    }

    private void printAdminMenu() {
        System.out.println();
        System.out.println("===== 관리자 메뉴 =====");
        System.out.println("1. 현재 재고 확인 및 음료 재고 보충");
        System.out.println("2. 자판기 보유 금액 확인 및 거스름돈 보충");
        System.out.println("0. 관리자 모드 종료");
        System.out.println("exit. 이전 화면으로 돌아가기");
        System.out.println("=================================================");
    }

    private void restockDrink() {
        System.out.println("재고 보충을 취소하려면 exit을 입력하세요.");

        Integer drinkNumber = inputIntegerOrExit("재고를 채울 음료 번호를 입력하세요: ");

        if (!machineState.isRunning()) {
            return;
        }

        if (drinkNumber == null) {
            System.out.println("재고 보충을 취소하고 관리자 메뉴로 돌아갑니다.");
            return;
        }

        if (drinkNumber < 1 || drinkNumber > inventory.size()) {
            System.out.println("잘못된 음료 번호입니다.");
            return;
        }

        Integer count = inputIntegerOrExit("추가할 재고 수량을 입력하세요: ");

        if (!machineState.isRunning()) {
            return;
        }

        if (count == null) {
            System.out.println("재고 보충을 취소하고 관리자 메뉴로 돌아갑니다.");
            return;
        }

        if (count <= 0) {
            System.out.println("재고 수량은 1개 이상이어야 합니다.");
            return;
        }

        inventory.addStock(drinkNumber, count);
        System.out.println("[관리자 메시지] 재고가 보충되었습니다.");
    }

    private void refillCash() {
        System.out.println();
        System.out.println("보충 가능한 단위: 50000원, 10000원, 5000원, 1000원, 500원, 100원");
        System.out.println("거스름돈 보충을 취소하려면 exit을 입력하세요.");

        Integer unit = inputIntegerOrExit("보충할 금액 단위를 입력하세요: ");

        if (!machineState.isRunning()) {
            return;
        }

        if (unit == null) {
            System.out.println("거스름돈 보충을 취소하고 관리자 메뉴로 돌아갑니다.");
            return;
        }

        if (!cashStorage.isSupportedUnit(unit)) {
            System.out.println("지원하지 않는 금액 단위입니다.");
            System.out.println("보충 가능한 단위: 50000원, 10000원, 5000원, 1000원, 500원, 100원");
            return;
        }

        Integer count = inputIntegerOrExit("보충할 개수를 입력하세요: ");

        if (!machineState.isRunning()) {
            return;
        }

        if (count == null) {
            System.out.println("거스름돈 보충을 취소하고 관리자 메뉴로 돌아갑니다.");
            return;
        }

        if (count <= 0) {
            System.out.println("개수는 1개 이상이어야 합니다.");
            return;
        }

        cashStorage.refill(unit, count);
        System.out.println("[관리자 메시지] 거스름돈이 보충되었습니다.");
    }

    private Integer inputIntegerOrExit(String message) {
        while (machineState.isRunning()) {
            String input = inputHandler.inputText(message);

            if (!machineState.isRunning()) {
                return null;
            }

            machineState.resetRemainingSeconds();

            if (input.equalsIgnoreCase("exit")) {
                return null;
            }

            int number = inputHandler.parseInt(input);

            if (number == -1) {
                System.out.println("숫자만 입력해주세요. 이전 화면으로 돌아가려면 exit을 입력하세요.");
                continue;
            }

            return number;
        }

        return null;
    }
}