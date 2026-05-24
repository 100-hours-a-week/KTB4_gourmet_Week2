package org.example.machine;

import org.example.domain.DrinkItem;

public class Inventory {
    private final DrinkItem[] drinks;
    private final int[] stocks;

    public Inventory() {
        drinks = new DrinkItem[5];
        stocks = new int[5];

        drinks[0] = new DrinkItem("콜라", 1000, 500);
        drinks[1] = new DrinkItem("사이다", 1500, 500);
        drinks[2] = new DrinkItem("환타", 2000, 500);
        drinks[3] = new DrinkItem("커피", 2500, 300);
        drinks[4] = new DrinkItem("이온음료", 3000, 500);

        for (int i = 0; i < stocks.length; i++) {
            stocks[i] = 10;
        }
    }

    public synchronized void printMenu() {
        for (int i = 0; i < drinks.length; i++) {
            System.out.print(i + 1 + ". ");
            System.out.print(drinks[i].getName() + " - " + drinks[i].getPrice() + "원");
            System.out.println(" / 재고: " + stocks[i] + "개");
        }
    }

    public synchronized DrinkItem getDrink(int selectedNumber) {
        return drinks[selectedNumber - 1];
    }

    public synchronized boolean hasStock(int selectedNumber) {
        return stocks[selectedNumber - 1] > 0;
    }

    public synchronized void decreaseStock(int selectedNumber) {
        stocks[selectedNumber - 1]--;
    }

    public synchronized void addStock(int selectedNumber, int count) {
        stocks[selectedNumber - 1] += count;
    }

    public synchronized void printStock() {
        System.out.println();
        System.out.println("===== 현재 음료 재고 =====");

        for (int i = 0; i < drinks.length; i++) {
            System.out.println((i + 1) + ". " + drinks[i].getName() + ": " + stocks[i] + "개");
        }
    }

    public int size() {
        return drinks.length;
    }
}