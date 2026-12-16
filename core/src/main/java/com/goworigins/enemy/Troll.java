package com.goworigins.enemy;

import com.goworigins.animation.EnemyAnimator;
import com.goworigins.animation.FrameSet;

/**
 * Troll: jefe final. Aparece cuando se bendicen todos los arboles sagrados.
 * Tiene las mayores estadisticas de todos los enemigos.
 */
public class Troll extends Enemy {

    public static final int HEALTH = 1000;

    private static final String BASE = "sprites/Enemies/troll/";
    private static final float DRAW_HEIGHT = 300f;

    // Duracion de cada ataque (tambien es lo que dura su animacion)
    public static final float HIT_TIME = 0.8f;
    public static final float STOMP_TIME = 0.7f;
    public static final float SLAM_TIME = 1.3f;

    private final EnemyAnimator animator = new EnemyAnimator();

    public Troll(float x, float y) {
        // Caja de colision en los pies; el sprite es mucho mas grande
        super(x, y, 100, 80, HEALTH, EnemyType.BOSS);

        animator.put(EnemyAnimator.Anim.IDLE,
            FrameSet.sequence(BASE + "idle/idle").toHeight(DRAW_HEIGHT).duration(1.0f));

        animator.put(EnemyAnimator.Anim.WALK,
            FrameSet.sequence(BASE + "caminar/caminar").toHeight(DRAW_HEIGHT).duration(0.8f));

        animator.put(EnemyAnimator.Anim.ATTACK,
            FrameSet.sequence(BASE + "golpe/golpe").toHeight(DRAW_HEIGHT).duration(HIT_TIME).loop(false));

        animator.put(EnemyAnimator.Anim.ATTACK2,
            FrameSet.sequence(BASE + "pisoton/pisoton").toHeight(DRAW_HEIGHT).duration(STOMP_TIME).loop(false));

        animator.put(EnemyAnimator.Anim.ATTACK3,
            FrameSet.sequence(BASE + "golpePilar/golpePilar").toHeight(DRAW_HEIGHT).duration(SLAM_TIME).loop(false));

        animator.put(EnemyAnimator.Anim.DAMAGE,
            FrameSet.files(BASE + "daño/daño.PNG").toHeight(DRAW_HEIGHT).duration(0.3f).loop(false));

        animator.put(EnemyAnimator.Anim.DEATH,
            FrameSet.sequence(BASE + "muerte/muerte").toHeight(DRAW_HEIGHT).duration(2.0f).loop(false));
    }

    @Override
    public void takeDamage(int damage) {

        if (!isAlive()) {
            return;
        }

        super.takeDamage(damage);

        if (!isAlive()) {
            animator.set(EnemyAnimator.Anim.DEATH);
            return;
        }

        // El jefe no se aturde: solo muestra el golpe si esta quieto o caminando
        EnemyAnimator.Anim current = animator.getCurrent();

        if (current == EnemyAnimator.Anim.IDLE || current == EnemyAnimator.Anim.WALK) {
            animator.set(EnemyAnimator.Anim.DAMAGE);
        }
    }

    public EnemyAnimator getAnimator() {
        return animator;
    }

    public void dispose() {
        animator.dispose();
    }
}
