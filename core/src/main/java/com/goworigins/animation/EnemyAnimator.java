package com.goworigins.animation;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.EnumMap;

/**
 * Maneja las animaciones de un enemigo. Si a un estado le faltan sprites,
 * usa la animacion IDLE; si tampoco hay, el renderer dibuja un rectangulo.
 */
public class EnemyAnimator {

    public enum Anim {
        IDLE, WALK, ATTACK, ATTACK2, ATTACK3, SUMMON, DAMAGE, DEATH
    }

    // Duracion de una animacion "sin sprites", para que la IA no se quede esperando
    private static final float MISSING_ANIMATION_DURATION = 0.5f;

    private final EnumMap<Anim, FrameSet> sets = new EnumMap<>(Anim.class);

    private Anim current = Anim.IDLE;
    private float time = 0f;

    public void put(Anim anim, FrameSet set) {
        sets.put(anim, set);
    }

    public void set(Anim anim) {

        if (current == Anim.DEATH) {
            return; // la muerte no se interrumpe
        }

        if (current != anim) {
            current = anim;
            time = 0f;
        }
    }

    public void update(float delta) {
        time += delta;
    }

    public Anim getCurrent() {
        return current;
    }

    private FrameSet ownSet() {

        FrameSet set = sets.get(current);

        return (set == null || set.isEmpty()) ? null : set;
    }

    public FrameSet getActiveSet() {

        FrameSet set = ownSet();

        if (set != null) {
            return set;
        }

        FrameSet idle = sets.get(Anim.IDLE);

        return (idle == null || idle.isEmpty()) ? null : idle;
    }

    public boolean isFinished() {

        FrameSet own = ownSet();

        if (own == null) {
            return time >= MISSING_ANIMATION_DURATION;
        }

        return own.isFinished(time);
    }

    public TextureRegion getFrame() {

        FrameSet set = getActiveSet();

        return set == null ? null : set.getFrame(time);
    }

    public float getScale() {

        FrameSet set = getActiveSet();

        return set == null ? 1f : set.getScale();
    }

    public void dispose() {

        for (FrameSet set : sets.values()) {
            set.dispose();
        }
    }
}
