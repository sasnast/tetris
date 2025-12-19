package com.tetris;
import javax.swing.Timer;

public class GameSpeed {
    private Timer timer;
    private int speed = 1; // 0=медленно, 1=нормально, 2=быстро

    public GameSpeed(Timer timer) {
        this.timer = timer;
    }
    // Переключить скорость
    public void toggle() {
        speed = (speed + 1) % 3; // 0→1→2→0...
        setTimerDelay();
    }
    // Установить задержку таймера
    private void setTimerDelay() {
        int newDelay;
        if (speed == 0) {
            newDelay = 800;      // Медленно
        } else if (speed == 1) {
            newDelay = 500;      // Нормально
        } else {
            newDelay = 250;      // Быстро
        }
        timer.setDelay(newDelay);
        System.out.println("Установлена задержка: " + newDelay + "мс");
    }
    public String getName() {
        if (speed == 0) return "Медленно";
        if (speed == 1) return "Нормально";
        return "Быстро";
    }

}