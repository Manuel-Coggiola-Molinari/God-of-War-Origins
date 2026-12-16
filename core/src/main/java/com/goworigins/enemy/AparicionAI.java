package com.goworigins.enemy;

import com.goworigins.animation.EnemyAnimator;
import com.goworigins.player.Player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AparicionAI {

    // ===================== AJUSTES (provisorios) =====================
    private static final float DETECTION_RANGE = 450f;
    private static final float ATTACK_RANGE = 320f;
    private static final float RETREAT_RANGE = 140f;
    private static final float SPEED = 55f;
    private static final float ATTACK_COOLDOWN = 2.5f;
    private static final float SUMMON_INTERVAL = 15f;
    private static final float FIRST_SUMMON_DELAY = 5f;
    private static final int PROJECTILE_DAMAGE = 12;   // entre el Draugr (10) y... la Pesadilla (10)
    // =================================================================

    private float attackTimer = 1.5f;
    private float summonTimer = FIRST_SUMMON_DELAY;

    private boolean summonRequested = false;
    private boolean engaged = false;

    private final List<PesadillaProjectile> projectiles = new ArrayList<>();

    public void update(Aparicion enemy, Player player, float delta) {

        EnemyAnimator animator = enemy.getAnimator();
        animator.update(delta);

        if (!enemy.isAlive()) {
            engaged = false;
            animator.set(EnemyAnimator.Anim.DEATH);
            updateProjectiles(player, delta);
            return;
        }

        float playerX = player.getX() + 25;
        float playerY = player.getY() + 25;

        // Recibiendo dano: espera a que termine la animacion
        if (animator.getCurrent() == EnemyAnimator.Anim.DAMAGE) {

            if (!animator.isFinished()) {
                updateProjectiles(player, delta);
                return;
            }

            animator.set(EnemyAnimator.Anim.IDLE);
        }

        // Invocando: al terminar la animacion pide las Pesadillas
        if (animator.getCurrent() == EnemyAnimator.Anim.SUMMON) {

            if (animator.isFinished()) {
                summonRequested = true;
                summonTimer = SUMMON_INTERVAL;
                animator.set(EnemyAnimator.Anim.IDLE);
            }

            updateProjectiles(player, delta);
            return;
        }

        // Atacando: al terminar la animacion lanza la bola de magia
        if (animator.getCurrent() == EnemyAnimator.Anim.ATTACK) {

            if (animator.isFinished()) {

                projectiles.add(new PesadillaProjectile(
                    enemy.getCenterX(),
                    enemy.getCenterY() + 10,
                    playerX,
                    playerY,
                    PROJECTILE_DAMAGE
                ));

                attackTimer = ATTACK_COOLDOWN;
                animator.set(EnemyAnimator.Anim.IDLE);
            }

            updateProjectiles(player, delta);
            return;
        }

        engaged = false;

        if (attackTimer > 0) {
            attackTimer -= delta;
        }

        if (player.isAlive()) {

            float dx = playerX - enemy.getCenterX();
            float dy = playerY - enemy.getCenterY();

            float distance = (float) Math.sqrt(dx * dx + dy * dy);

            if (distance <= DETECTION_RANGE && distance > 0) {

                engaged = true;

                enemy.setFacingLeft(dx > 0);

                summonTimer -= delta;

                if (summonTimer <= 0) {

                    animator.set(EnemyAnimator.Anim.SUMMON);

                } else if (distance > ATTACK_RANGE) {

                    enemy.move(dx / distance * SPEED * delta, dy / distance * SPEED * delta);

                } else if (distance < RETREAT_RANGE) {

                    enemy.move(-dx / distance * SPEED * delta, -dy / distance * SPEED * delta);

                } else if (attackTimer <= 0) {

                    animator.set(EnemyAnimator.Anim.ATTACK);
                }
            }
        }

        updateProjectiles(player, delta);
    }

    private void updateProjectiles(Player player, float delta) {

        Iterator<PesadillaProjectile> iterator = projectiles.iterator();

        while (iterator.hasNext()) {

            PesadillaProjectile projectile = iterator.next();
            projectile.update(delta);

            if (player.isAlive() && projectile.hitsPlayer(player.getX(), player.getY())) {
                player.takeDamage(projectile.getDamage());
                projectile.startImpact();
            }

            if (!projectile.isActive()) {
                iterator.remove();
            }
        }
    }

    // true una vez cuando termina de invocar: hay que crear 2 Pesadillas
    public boolean consumeSummonRequest() {

        if (summonRequested) {
            summonRequested = false;
            return true;
        }

        return false;
    }

    public boolean isEngaged() {
        return engaged;
    }

    public List<PesadillaProjectile> getProjectiles() {
        return projectiles;
    }
}
