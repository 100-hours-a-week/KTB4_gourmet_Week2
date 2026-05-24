package org.example.domain;

public class DrinkItem extends Drink {
    public DrinkItem(String name, int price, int volume) {
        super(name, price, volume);
    }

    public void printInfo(int number) {
        System.out.println(number + ". " + getName() + " - " + getPrice() + "원 (" + getVolume() + "ml)");
    }
}