package com.goworigins.combat;

public class BarraEspecial {

    private final int killsRequired;
    private int kills = 0;

    public BarraEspecial(int killsRequired) {
        this.killsRequired = killsRequired;
    }
    public void addKill() {
        if (kills < killsRequired) {
            kills++;
        }
    }

    public boolean isFull() {
        return kills >= killsRequired;
    }

    public void consume() {
        kills = 0;
    }

    public void fill() {
        kills = killsRequired;
    }

    public float getProgress() {
        return (float) kills / killsRequired;
    }
}
