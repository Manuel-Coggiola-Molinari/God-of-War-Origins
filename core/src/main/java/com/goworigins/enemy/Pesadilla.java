package com.goworigins.enemy;

import com.goworigins.animation.EnemyAnimator;
import com.goworigins.animation.FrameSet;

public class Pesadilla extends Enemy {

    private static final String BASE = "sprites/Enemies/Pesadilla/";

    // Los sprites se dibujan a un tercio de su tamano, centrados en la caja
    private static final float SCALE = 1f / 3f;

    private final EnemyAnimator animator = new EnemyAnimator();

    public Pesadilla(float x, float y, int health) {
        super(x, y, health, EnemyType.COMMON);

        animator.put(EnemyAnimator.Anim.IDLE,
            FrameSet.sheet(BASE + "idle.png", 96, 144)
                .frameTime(0.15f).pingPong(true).scale(SCALE).centeredY(true));

        animator.put(EnemyAnimator.Anim.ATTACK,
            FrameSet.sheet(BASE + "ataque.png", 103, 90)
                .frameTime(0.12f).loop(false).scale(SCALE).centeredY(true));

        animator.put(EnemyAnimator.Anim.DAMAGE,
            FrameSet.sheet(BASE + "daño.png", 120, 90)
                .frameTime(0.15f).loop(false).scale(SCALE).centeredY(true));

        // Derrota: una imagen larga de 10 frames (99x100). Si no esta, prueba con
        // los archivos sueltos de la carpeta derrota/ y, por ultimo, con el frame de dano.
        FrameSet death = FrameSet.sheet(BASE + "derrota.PNG", 99, 100);

        if (death.isEmpty()) {
            death = FrameSet.sequence(BASE + "derrota/pesadillaDerrota");
        }

        if (death.isEmpty()) {
            death = FrameSet.sheet(BASE + "daño.png", 120, 90);
        }

        animator.put(EnemyAnimator.Anim.DEATH,
            death.frameTime(0.10f).loop(false).scale(SCALE).centeredY(true));
    }

    public EnemyAnimator getAnimator() {
        return animator;
    }

    public void dispose() {
        animator.dispose();
    }
}
