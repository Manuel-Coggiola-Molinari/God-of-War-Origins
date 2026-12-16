package com.goworigins.combat;

import com.badlogic.gdx.math.Rectangle;
import com.goworigins.building.BuildingSystem;
import com.goworigins.collision.CollisionManager;
import com.goworigins.enemy.Enemy;
import com.goworigins.enemy.EnemyType;
import com.goworigins.player.CharacterType;
import com.goworigins.player.Player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CombatSystem {

    private final float attackRange = 70;

    // Laufey (arco)
    private static final float ARROW_SPEED = 550f;
    private static final float ARROW_MAX_DISTANCE = 450f;
    private static final float ARROW_SIZE = 12f;
    private static final float ARROW_SPAWN_OFFSET = 25f;

    private static final float MAX_ATTACK_DURATION = 0.5f;

    private CharacterType character = CharacterType.KRATOS;

    private final List<Proyectil> proyectiles = new ArrayList<>();

    private final int killsRequired = 10;
    private final float rageDuration = 8f;
    private final int rageDamageMultiplier = 3;

    private int rageCharge = 0;
    private boolean rageActive = false;
    private float rageTimer = 0f;

    private boolean attacking = false;
    private float attackTimer = 0f;
    private float cooldownTimer = 0f;

    public Enemy attack(
        Player player,
        List<Enemy> enemies,
        float directionX,
        float directionY
    ) {

        if (cooldownTimer > 0 || attacking) {
            return null;
        }

        float attackX =
            player.getX() + 25 + directionX * attackRange;

        float attackY =
            player.getY() + 25 + directionY * attackRange;

        Rectangle attackArea = new Rectangle(
            attackX - 25,
            attackY - 25,
            50,
            50
        );

        for (Enemy enemy : enemies) {

            if (enemy == null || !enemy.isAlive()) {
                continue;
            }

            Rectangle enemyArea = new Rectangle(
                enemy.getX(),
                enemy.getY(),
                enemy.getWidth(),
                enemy.getHeight()
            );

            if (attackArea.overlaps(enemyArea)) {

                startAttack();

                boolean wasAlive = enemy.isAlive();

                int damage = character.getDamage();

                if (rageActive) {

                    if (enemy.getType() == EnemyType.COMMON) {
                        damage = enemy.getHealth();
                    } else {
                        damage = character.getDamage() * rageDamageMultiplier;
                    }
                }

                enemy.takeDamage(damage);

                if (wasAlive && !enemy.isAlive() && !rageActive) {

                    rageCharge++;

                    if (rageCharge > killsRequired) {
                        rageCharge = killsRequired;
                    }
                }

                return enemy;
            }
        }

        // Aunque no golpee, el ataque consume su tiempo de reutilización.
        startAttack();

        return null;
    }

    public void setCharacter(CharacterType character) {
        this.character = character;
        attacking = false;
        attackTimer = 0f;
        cooldownTimer = 0f;
    }

    public boolean canAttack() {
        return cooldownTimer <= 0 && !attacking;
    }

    private void startAttack() {
        attacking = true;
        attackTimer = Math.min(MAX_ATTACK_DURATION, character.getCooldown());
        cooldownTimer = character.getCooldown();
    }

    // =========================================================
    // LAUFEY - disparo de flecha en cualquier direccion (360)
    // =========================================================
    public boolean shoot(Player player, float directionX, float directionY) {

        if (!canAttack()) {
            return false;
        }

        float length = (float) Math.sqrt(
            directionX * directionX + directionY * directionY
        );

        if (length == 0) {
            return false;
        }

        directionX /= length;
        directionY /= length;

        startAttack();

        spawnArrow(
            player.getX() + 25 + directionX * ARROW_SPAWN_OFFSET,
            player.getY() + 25 + directionY * ARROW_SPAWN_OFFSET,
            directionX,
            directionY,
            ARROW_SPEED,
            ARROW_MAX_DISTANCE,
            character.getDamage()
        );

        return true;
    }

    // Flecha generica (la usa tambien la Lluvia de Flechas)
    public void spawnArrow(
        float x,
        float y,
        float dirX,
        float dirY,
        float speed,
        float range,
        int damage
    ) {
        proyectiles.add(new Proyectil(x, y, dirX, dirY, speed, range, ARROW_SIZE, damage));
    }

    /**
     * Mueve las flechas, las elimina si chocan con el mapa o estructuras
     * y aplica dano a los enemigos que impactan.
     *
     * @return enemigos danados en este frame (sin repetidos)
     */
    public List<Enemy> updateProjectiles(
        float delta,
        List<Enemy> enemies,
        CollisionManager collisionManager,
        BuildingSystem buildingSystem
    ) {

        List<Enemy> hitEnemies = new ArrayList<>();

        Iterator<Proyectil> iterator = proyectiles.iterator();

        while (iterator.hasNext()) {

            Proyectil proyectil = iterator.next();

            proyectil.update(delta);

            if (!proyectil.isActive()) {
                iterator.remove();
                continue;
            }

            Rectangle hitbox = proyectil.getHitbox();

            if (
                !collisionManager.canMoveTo(hitbox.x, hitbox.y, hitbox.width, hitbox.height)
                    ||
                    !buildingSystem.canMoveTo(hitbox.x, hitbox.y, hitbox.width, hitbox.height)
            ) {
                iterator.remove();
                continue;
            }

            for (Enemy enemy : enemies) {

                if (enemy == null || !enemy.isAlive()) {
                    continue;
                }

                Rectangle enemyArea = new Rectangle(
                    enemy.getX(),
                    enemy.getY(),
                    enemy.getWidth(),
                    enemy.getHeight()
                );

                if (hitbox.overlaps(enemyArea)) {

                    enemy.takeDamage(proyectil.getDamage());

                    if (!hitEnemies.contains(enemy)) {
                        hitEnemies.add(enemy);
                    }

                    iterator.remove();
                    break;
                }
            }
        }

        return hitEnemies;
    }

    public List<Proyectil> getProyectiles() {
        return proyectiles;
    }

    public boolean activateRage() {

        if (rageActive || rageCharge < killsRequired) {
            return false;
        }

        rageActive = true;
        rageTimer = rageDuration;
        rageCharge = 0;

        return true;
    }

    public void update(float delta) {

        if (cooldownTimer > 0) {
            cooldownTimer -= delta;

            if (cooldownTimer < 0) {
                cooldownTimer = 0;
            }
        }

        if (attacking) {
            attackTimer -= delta;

            if (attackTimer <= 0) {
                attacking = false;
            }
        }

        if (rageActive) {
            rageTimer -= delta;

            if (rageTimer <= 0) {
                rageTimer = 0;
                rageActive = false;
            }
        }
    }

    public boolean isRageActive() {
        return rageActive;
    }

    public boolean isRageReady() {
        return rageCharge >= killsRequired && !rageActive;
    }

    public int getRageCharge() {
        return rageCharge;
    }

    public int getKillsRequired() {
        return killsRequired;
    }

    public float getRageTimeRemaining() {
        return rageTimer;
    }

    public boolean isAttacking() {
        return attacking;
    }
}
