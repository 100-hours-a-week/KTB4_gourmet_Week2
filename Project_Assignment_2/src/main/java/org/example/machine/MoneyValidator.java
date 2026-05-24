package org.example.machine;

public class MoneyValidator {
    public boolean isValidMoneyUnit(int money) {
        return money > 0 && money % 100 == 0;
    }

    public boolean isEnoughMoney(int inputMoney, int price) {
        return inputMoney >= price;
    }
}