package org.example.machine;

public class CashStorage {
    private final int[] units = {50000, 10000, 5000, 1000, 500, 100};
    private final int[] counts = {1, 5, 10, 50, 100, 2};

    public synchronized void addMoneyByAmount(int amount) {
        int remaining = amount;

        for (int i = 0; i < units.length; i++) {
            int count = remaining / units[i];

            if (count > 0) {
                counts[i] += count;
                remaining %= units[i];
            }
        }
    }

    public synchronized boolean canReturnChange(int change) {
        int[] tempCounts = counts.clone();
        int remaining = change;

        for (int i = 0; i < units.length; i++) {
            int count = Math.min(remaining / units[i], tempCounts[i]);

            if (count > 0) {
                remaining -= count * units[i];
            }
        }

        return remaining == 0;
    }

    public synchronized int[] returnChange(int change) {
        int[] returnedCounts = new int[units.length];

        if (!canReturnChange(change)) {
            return returnedCounts;
        }

        int remaining = change;

        for (int i = 0; i < units.length; i++) {
            int count = Math.min(remaining / units[i], counts[i]);

            if (count > 0) {
                counts[i] -= count;
                returnedCounts[i] = count;
                remaining -= count * units[i];
            }
        }

        return returnedCounts;
    }

    public synchronized void refill(int unit, int count) {
        int index = findUnitIndex(unit);

        if (index != -1) {
            counts[index] += count;
        }
    }

    public boolean isSupportedUnit(int unit) {
        return findUnitIndex(unit) != -1;
    }

    public synchronized void printCashStatus() {
        System.out.println();
        System.out.println("===== 자판기 보유 금액 =====");

        for (int i = 0; i < units.length; i++) {
            if (units[i] >= 1000) {
                System.out.println(units[i] + "원: " + counts[i] + "장");
            } else {
                System.out.println(units[i] + "원: " + counts[i] + "개");
            }
        }

        System.out.println("총 보유 금액: " + getTotalMoney() + "원");
    }

    public int[] getUnits() {
        return units.clone();
    }

    private int getTotalMoney() {
        int total = 0;

        for (int i = 0; i < units.length; i++) {
            total += units[i] * counts[i];
        }

        return total;
    }

    private int findUnitIndex(int unit) {
        for (int i = 0; i < units.length; i++) {
            if (units[i] == unit) {
                return i;
            }
        }

        return -1;
    }
}