package org.example.thread;

import org.example.state.MachineState;

public class CountdownThread extends Thread {
    private final MachineState machineState;

    public CountdownThread(MachineState machineState) {
        this.machineState = machineState;
    }

    @Override
    public void run() {
        while (machineState.isRunning()) {
            try {
                Thread.sleep(1000);

                machineState.decreaseRemainingSeconds();

                int remainingSeconds = machineState.getRemainingSeconds();

                if (remainingSeconds > 0 && remainingSeconds % 10 == 0) {
                    System.out.println("\n[시간 알림] 남은 시간: " + remainingSeconds + "초");
                }

                if (remainingSeconds <= 0) {
                    System.out.println("\n[시간 종료] 60초 동안 입력이 없어 자판기를 종료합니다.");
                    machineState.stop();

                    System.exit(0);
                }

            } catch (InterruptedException e) {
                System.out.println("[카운트다운 스레드] 종료되었습니다.");
                break;
            }
        }
    }
}