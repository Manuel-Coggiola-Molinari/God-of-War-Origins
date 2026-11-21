package com.goworigins.combat;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.goworigins.animation.AnimationManager;
import com.goworigins.player.Player;

/**
 * Lluvia de Flechas (ataque especial de Laufey).
 *
 * Fases: JUMP (salto) -> SPIN (vueltas lanzando flechas) -> LAND (aterrizaje).
 *
 * El sprite lluviaDeFlechas es media vuelta, asi que cada "vuelta completa"
 * es: frames 0..N-1 normales + frames N-1..0 invertidos horizontalmente.
 */
public class LluviaDeFlechas {

    private enum Phase { INACTIVE, JUMP, SPIN, LAND }

    // ===================== AJUSTES =====================
    private static final int SPIN_CYCLES = 5;               // vueltas completas
    private static final float SPIN_FRAME_DURATION = 0.04f; // seg por frame de la vuelta
    private static final float JUMP_FRAME_DURATION = 0.12f; // seg por frame del salto
    private static final float JUMP_HEIGHT = 60f;           // altura visual del salto

    // Aterrizaje: frames 3, 2, 1, 2 de "salto" (indices 2, 1, 0, 1) y vuelve al idle
    private static final int[] LAND_SEQUENCE = { 2, 1, 0, 1 };
    private static final float LAND_FRAME_DURATION = 0.12f;

    private static final int ARROWS_PER_VOLLEY = 12;        // flechas por tanda
    private static final float VOLLEY_INTERVAL = 0.15f;     // seg entre tandas
    private static final float VOLLEY_ANGLE_STEP = 17f;     // giro de cada tanda (grados)

    private static final float ARROW_SPEED = 600f;
    private static final float RADIUS = 400f;               // alcance de las flechas
    private static final int ARROW_DAMAGE = 100;            // mata enemigos comunes de un golpe
    // ===================================================

    private Phase phase = Phase.INACTIVE;
    private float timer = 0f;
    private float volleyTimer = 0f;
    private int volleyCount = 0;

    private AnimationManager jump;
    private AnimationManager spin;

    private TextureRegion currentFrame = null;
    private boolean flipped = false;
    private float heightOffset = 0f;

    public void start(AnimationManager jump, AnimationManager spin) {
        this.jump = jump;
        this.spin = spin;

        phase = Phase.JUMP;
        timer = 0f;
        volleyTimer = 0f;
        volleyCount = 0;

        refreshFrame();
    }

    public void cancel() {
        phase = Phase.INACTIVE;
        currentFrame = null;
        flipped = false;
        heightOffset = 0f;
    }

    public boolean isActive() {
        return phase != Phase.INACTIVE;
    }

    public void update(float delta, Player player, CombatSystem combatSystem) {

        if (phase == Phase.INACTIVE) {
            return;
        }

        timer += delta;

        switch (phase) {

            case JUMP: {
                float duration = jump.getFrameCount() * JUMP_FRAME_DURATION;

                if (timer >= duration) {
                    phase = Phase.SPIN;
                    timer -= duration;
                    volleyTimer = VOLLEY_INTERVAL; // primera tanda inmediata
                }
                break;
            }

            case SPIN: {
                volleyTimer += delta;

                while (volleyTimer >= VOLLEY_INTERVAL) {
                    volleyTimer -= VOLLEY_INTERVAL;
                    fireVolley(player, combatSystem);
                }

                float duration = spin.getFrameCount() * 2 * SPIN_FRAME_DURATION * SPIN_CYCLES;

                if (timer >= duration) {
                    phase = Phase.LAND;
                    timer -= duration;
                }
                break;
            }

            case LAND: {
                float duration = LAND_SEQUENCE.length * LAND_FRAME_DURATION;

                if (timer >= duration) {
                    cancel();
                    return;
                }
                break;
            }

            default:
                break;
        }

        refreshFrame();
    }

    private void fireVolley(Player player, CombatSystem combatSystem) {

        float centerX = player.getX() + 25f;
        float centerY = player.getY() + 25f;

        float baseAngle = volleyCount * VOLLEY_ANGLE_STEP;

        for (int i = 0; i < ARROWS_PER_VOLLEY; i++) {

            double angle = Math.toRadians(baseAngle + i * (360f / ARROWS_PER_VOLLEY));

            float dirX = (float) Math.cos(angle);
            float dirY = (float) Math.sin(angle);

            combatSystem.spawnArrow(
                centerX + dirX * 25f,
                centerY + dirY * 25f,
                dirX,
                dirY,
                ARROW_SPEED,
                RADIUS,
                ARROW_DAMAGE
            );
        }

        volleyCount++;
    }

    private void refreshFrame() {

        switch (phase) {

            case JUMP: {
                int n = jump.getFrameCount();
                int index = Math.min((int) (timer / JUMP_FRAME_DURATION), n - 1);

                currentFrame = jump.getFrame(index);
                flipped = false;
                heightOffset = JUMP_HEIGHT * Math.min(1f, timer / (n * JUMP_FRAME_DURATION));
                break;
            }

            case SPIN: {
                int n = spin.getFrameCount();
                int index = (int) (timer / SPIN_FRAME_DURATION) % (2 * n);

                if (index < n) {
                    currentFrame = spin.getFrame(index);
                    flipped = false;
                } else {
                    // Segunda mitad: frames al reves y espejados
                    currentFrame = spin.getFrame(2 * n - 1 - index);
                    flipped = true;
                }

                heightOffset = JUMP_HEIGHT;
                break;
            }

            case LAND: {
                int step = Math.min(
                    (int) (timer / LAND_FRAME_DURATION),
                    LAND_SEQUENCE.length - 1
                );
                int index = Math.min(LAND_SEQUENCE[step], jump.getFrameCount() - 1);

                currentFrame = jump.getFrame(index);
                flipped = false;

                // Baja durante los primeros 3 pasos; el ultimo ya esta en el suelo
                heightOffset = JUMP_HEIGHT
                    * Math.max(0f, 1f - timer / (3 * LAND_FRAME_DURATION));
                break;
            }

            default:
                currentFrame = null;
                break;
        }
    }

    public TextureRegion getFrame() { return currentFrame; }
    public boolean isFlipped() { return flipped; }
    public float getHeightOffset() { return heightOffset; }
}
