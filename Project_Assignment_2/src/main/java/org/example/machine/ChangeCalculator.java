package org.example.machine;

public class ChangeCalculator {
    public void printChange(int change, int[] units, int[] returnedCounts) {
        System.out.println();
        System.out.println("거스름돈: " + change + "원");

        for (int i = 0; i < units.length; i++) {
            if (returnedCounts[i] > 0) {
                if (units[i] >= 1000) {
                    System.out.println(units[i] + "원: " + returnedCounts[i] + "장");
                } else {
                    System.out.println(units[i] + "원: " + returnedCounts[i] + "개");
                }
            }
        }
    }
}