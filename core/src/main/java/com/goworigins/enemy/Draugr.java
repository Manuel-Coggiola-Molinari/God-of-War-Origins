package com.goworigins.enemy;

import com.goworigins.animation.EnemyAnimator;
import com.goworigins.animation.FrameSet;

public class Draugr extends Enemy {

    private static final String BASE = "sprites/Enemies/Draugr/";

    private final EnemyAnimator animator = new EnemyAnimator();

    public Draugr(float x, float y, int health) {
        this(x, y, health, EnemyType.COMMON);
    }

    public Draugr(float x, float y, int health, EnemyType type) {
        super(x, y, health, type);

        // Mismos tamanos de dibujo que tenia el DraugrRenderer:
        // normal 80x128 a 48 px bajo la caja; ataque 120x167 a 39 px bajo la caja
        animator.put(EnemyAnimator.Anim.IDLE,
            FrameSet.sheet(BASE + "idle.png", 84, 128).frameTime(0.75f).drawSize(80, 128).yOffset(-48));

        animator.put(EnemyAnimator.Anim.WALK,
            FrameSet.sheet(BASE + "walk.png", 80, 128).frameTime(0.15f).drawSize(80, 128).yOffset(-48));

        animator.put(EnemyAnimator.Anim.ATTACK,
            FrameSet.sheet(BASE + "attack.png", 128, 167).frameTime(0.15f).loop(false).drawSize(120, 167).yOffset(-39));

        animator.put(EnemyAnimator.Anim.DAMAGE,
            FrameSet.sheet(BASE + "damage.png", 114, 120).frameTime(0.20f).loop(false).drawSize(80, 128).yOffset(-48));

        animator.put(EnemyAnimator.Anim.DEATH,
            FrameSet.sheet(BASE + "death.png", 96, 128).frameTime(0.15f).loop(false).drawSize(80, 128).yOffset(-48));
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

    public void updateAnimations(float delta) {

        animator.update(delta);

        EnemyAnimator.Anim current = animator.getCurrent();

        if (
            (current == EnemyAnimator.Anim.ATTACK || current == EnemyAnimator.Anim.DAMAGE)
                && animator.isFinished()
        ) {
            animator.set(EnemyAnimator.Anim.IDLE);
        }
    }

    public void dispose() {
        animator.dispose();
    }
}
