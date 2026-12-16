package com.goworigins.enemy;

import com.goworigins.animation.EnemyAnimator;
import com.goworigins.animation.FrameSet;

/**
 * Aparicion: enemigo de elite de las ruinas. Lanza bolas de magia e invoca Pesadillas.
 * Vuela, por eso no respeta colisiones (igual que la Pesadilla).
 */
public class Aparicion extends Enemy {

    public static final int HEALTH = 200;

    private static final String BASE = "sprites/Enemies/Aparición/";
    private static final float DRAW_HEIGHT = 125f;

    private final EnemyAnimator animator = new EnemyAnimator();

    public Aparicion(float x, float y) {
        super(x, y, 60, 90, HEALTH, EnemyType.ELITE);

        animator.put(EnemyAnimator.Anim.IDLE,
            FrameSet.sequence(BASE + "idle/aparicionIdle").toHeight(DRAW_HEIGHT).duration(0.9f));

        animator.put(EnemyAnimator.Anim.ATTACK,
            FrameSet.sequence(BASE + "atacar/aparicionAtaque").toHeight(DRAW_HEIGHT).duration(1.0f).loop(false));

        animator.put(EnemyAnimator.Anim.SUMMON,
            FrameSet.sequence(BASE + "invocar/aparicionInvocar").toHeight(DRAW_HEIGHT).duration(1.2f).loop(false));

        animator.put(EnemyAnimator.Anim.DAMAGE,
            FrameSet.files(BASE + "aparicionDanio.PNG").toHeight(DRAW_HEIGHT).duration(0.4f).loop(false));

        animator.put(EnemyAnimator.Anim.DEATH,
            FrameSet.sequence(BASE + "muerte/aparicionMuerte").toHeight(DRAW_HEIGHT).duration(1.0f).loop(false));
    }

    @Override
    public void takeDamage(int damage) {

        if (!isAlive()) {
            return;
        }

        super.takeDamage(damage);

        animator.set(isAlive() ? EnemyAnimator.Anim.DAMAGE : EnemyAnimator.Anim.DEATH);
    }

    public EnemyAnimator getAnimator() {
        return animator;
    }

    public void dispose() {
        animator.dispose();
    }
}
