package com.goworigins.enemy;

import com.goworigins.animation.EnemyAnimator;
import com.goworigins.building.Building;
import com.goworigins.building.BuildingSystem;
import com.goworigins.collision.CollisionManager;
import com.goworigins.player.Player;

public class TrollAI {

    private enum Attack { NONE, HIT, STOMP, SLAM }

    // ===================== AJUSTES (provisorios) =====================
    private static final float DETECTION_RANGE = 700f;
    private static final float SPEED = 55f;
    private static final float STOP_RANGE = 120f;

    // Golpe normal: individual, sin dano en area
    private static final float HIT_RANGE = 150f;
    private static final int HIT_DAMAGE = 30;
    private static final float HIT_COOLDOWN = 2f;

    // Pisoton: cuando se le acercan mucho; area chica (como su sombra)
    private static final float STOMP_TRIGGER = 110f;
    private static final float STOMP_RADIUS = 130f;
    private static final int STOMP_DAMAGE = 45;
    private static final float STOMP_COOLDOWN = 4f;

    // Golpe con el pilar al piso: area mayor
    private static final float SLAM_TRIGGER = 300f;
    private static final float SLAM_RADIUS = 260f;
    private static final int SLAM_DAMAGE = 60;
    private static final float SLAM_COOLDOWN = 9f;

    private static final int WALL_DAMAGE = 50;
    private static final float PLAYER_RADIUS = 25f;
    // =================================================================

    private final CollisionManager collisionManager;
    private final BuildingSystem buildingSystem;

    private Attack attack = Attack.NONE;
    private float attackTimer = 0f;

    private float hitCooldown = 0f;
    private float stompCooldown = 0f;
    private float slamCooldown = 3f;

    private Building wallTarget = null;
    private boolean engaged = false;

    public TrollAI(CollisionManager collisionManager, BuildingSystem buildingSystem) {
        this.collisionManager = collisionManager;
        this.buildingSystem = buildingSystem;
    }

    public void update(Troll troll, Player player, float delta) {

        EnemyAnimator animator = troll.getAnimator();
        animator.update(delta);

        if (!troll.isAlive()) {
            engaged = false;
            attack = Attack.NONE;
            animator.set(EnemyAnimator.Anim.DEATH);
            return;
        }

        if (animator.getCurrent() == EnemyAnimator.Anim.DAMAGE && animator.isFinished()) {
            animator.set(EnemyAnimator.Anim.IDLE);
        }

        hitCooldown -= delta;
        stompCooldown -= delta;
        slamCooldown -= delta;

        float dx = (player.getX() + 25) - troll.getCenterX();
        float dy = (player.getY() + 25) - troll.getCenterY();
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        // ---- Ejecutando un ataque: espera a que termine y aplica el dano ----
        if (attack != Attack.NONE) {

            attackTimer -= delta;

            if (attackTimer <= 0) {
                resolveAttack(player, distance);
                attack = Attack.NONE;
                wallTarget = null;
                animator.set(EnemyAnimator.Anim.IDLE);
            }

            return;
        }

        engaged = player.isAlive() && distance <= DETECTION_RANGE;

        if (!engaged || distance <= 0) {

            if (animator.getCurrent() == EnemyAnimator.Anim.WALK) {
                animator.set(EnemyAnimator.Anim.IDLE);
            }

            return;
        }

        troll.setFacingLeft(dx > 0);

        float directionX = dx / distance;
        float directionY = dy / distance;

        // ---- Elegir ataque ----
        if (distance <= STOMP_TRIGGER && stompCooldown <= 0) {

            start(Attack.STOMP, animator, Troll.STOMP_TIME, EnemyAnimator.Anim.ATTACK2);
            return;
        }

        if (distance <= SLAM_TRIGGER && distance > STOMP_TRIGGER && slamCooldown <= 0) {

            start(Attack.SLAM, animator, Troll.SLAM_TIME, EnemyAnimator.Anim.ATTACK3);
            return;
        }

        if (distance <= HIT_RANGE && hitCooldown <= 0) {

            start(Attack.HIT, animator, Troll.HIT_TIME, EnemyAnimator.Anim.ATTACK);
            return;
        }

        if (distance <= STOP_RANGE) {

            if (animator.getCurrent() == EnemyAnimator.Anim.WALK) {
                animator.set(EnemyAnimator.Anim.IDLE);
            }

            return;
        }

        // ---- Perseguir ----

        Building wall = buildingSystem.findWallInFront(
            troll.getX(),
            troll.getY(),
            troll.getWidth(),
            troll.getHeight(),
            directionX,
            directionY
        );

        if (wall != null) {

            // Un muro en el camino: lo golpea hasta romperlo
            if (hitCooldown <= 0) {
                wallTarget = wall;
                start(Attack.HIT, animator, Troll.HIT_TIME, EnemyAnimator.Anim.ATTACK);
            }

            return;
        }

        animator.set(EnemyAnimator.Anim.WALK);

        float stepX = directionX * SPEED * delta;
        float stepY = directionY * SPEED * delta;

        if (canMove(troll, troll.getX() + stepX, troll.getY())) {
            troll.move(stepX, 0);
        }

        if (canMove(troll, troll.getX(), troll.getY() + stepY)) {
            troll.move(0, stepY);
        }
    }

    private boolean canMove(Troll troll, float x, float y) {

        return collisionManager.canMoveTo(x, y, troll.getWidth(), troll.getHeight())
            && buildingSystem.canEnemyMoveTo(x, y, troll.getWidth(), troll.getHeight());
    }

    private void start(Attack type, EnemyAnimator animator, float time, EnemyAnimator.Anim anim) {

        attack = type;
        attackTimer = time;
        animator.set(anim);
    }

    private void resolveAttack(Player player, float distance) {

        switch (attack) {

            case HIT:
                hitCooldown = HIT_COOLDOWN;

                if (wallTarget != null) {
                    wallTarget.takeDamage(WALL_DAMAGE);
                } else if (player.isAlive() && distance <= HIT_RANGE + PLAYER_RADIUS) {
                    player.takeDamage(HIT_DAMAGE);
                }
                break;

            case STOMP:
                stompCooldown = STOMP_COOLDOWN;

                if (player.isAlive() && distance <= STOMP_RADIUS + PLAYER_RADIUS) {
                    player.takeDamage(STOMP_DAMAGE);
                }
                break;

            case SLAM:
                slamCooldown = SLAM_COOLDOWN;

                if (player.isAlive() && distance <= SLAM_RADIUS + PLAYER_RADIUS) {
                    player.takeDamage(SLAM_DAMAGE);
                }
                break;

            default:
                break;
        }
    }

    // Radio del area de dano que se esta preparando (0 si no hay): se dibuja como aviso
    public float getTelegraphRadius() {

        if (attack == Attack.STOMP) {
            return STOMP_RADIUS;
        }

        if (attack == Attack.SLAM) {
            return SLAM_RADIUS;
        }

        return 0f;
    }

    public boolean isEngaged() {
        return engaged;
    }
}
