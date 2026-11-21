package com.goworigins.player;

/**
 * Resistencia para correr (estilo Minecraft).
 * Correr la gasta; se regenera estando quieto o cerca de una fogata.
 * (Mas adelante el sistema de hambre va a influir en esto.)
 */
public class Stamina {

    // ===================== AJUSTES (provisorios) =====================
    public static final float MAX = 100f;
    private static final float DRAIN_PER_SECOND = 20f;        // 5 segundos corriendo
    private static final float REGEN_STILL_PER_SECOND = 25f;  // quieto
    private static final float REGEN_FIRE_PER_SECOND = 45f;   // cerca de la fogata
    private static final float RESUME_THRESHOLD = 25f;        // tras agotarse, hasta aca no se puede correr
    // =================================================================

    private float value = MAX;
    private boolean exhausted = false;

    public void update(float delta, boolean running, boolean standingStill, boolean nearFire) {

        if (running) {

            value -= DRAIN_PER_SECOND * delta;

            if (value <= 0) {
                value = 0;
                exhausted = true;
            }

            return;
        }

        float regen = 0f;

        if (nearFire) {
            regen = REGEN_FIRE_PER_SECOND;
        } else if (standingStill) {
            regen = REGEN_STILL_PER_SECOND;
        }

        value = Math.min(MAX, value + regen * delta);

        if (exhausted && value >= RESUME_THRESHOLD) {
            exhausted = false;
        }
    }

    public boolean canRun() {
        return !exhausted && value > 0;
    }

    public boolean isExhausted() {
        return exhausted;
    }

    public float getRatio() {
        return value / MAX;
    }
}
