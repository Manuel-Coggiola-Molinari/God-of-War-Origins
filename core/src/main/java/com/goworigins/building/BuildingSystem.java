package com.goworigins.building;

import com.badlogic.gdx.math.Rectangle;
import com.goworigins.collision.CollisionManager;
import com.goworigins.enemy.Enemy;
import com.goworigins.player.Player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BuildingSystem {

    // ===================== AJUSTES (provisorios) =====================
    public static final int WALL_PASSIVE_DAMAGE = 5;           // dano a enemigos que tocan el muro
    public static final float WALL_TICK_SECONDS = 1f;          // cada cuanto se aplica ese dano
    private static final float WALL_TOUCH_MARGIN = 10f;        // "tocar" el muro
    private static final float WALL_PROBE_DISTANCE = 8f;       // distancia a la que un enemigo ataca el muro

    public static final float REFUND_FRACTION = 0.5f;          // fraccion de materiales al demoler

    public static final float FIRE_HEAL_RADIUS = 160f;         // radio de curacion de la fogata
    public static final float FIRE_HEAL_PER_SECOND = 2f;       // vida por segundo
    // =================================================================

    private final List<Building> buildings = new ArrayList<>();

    public List<Building> getBuildings() {
        return buildings;
    }

    // =========================================================
    // CONSTRUCCION
    // =========================================================

    public boolean hasShelter() {

        for (Building building : buildings) {
            if (building.getType() == BuildingType.REFUGIO) {
                return true;
            }
        }

        return false;
    }

    // TODO (inventario de Pavon): comprobar y descontar los materiales de la estructura
    public boolean hasMaterials(BuildingType type) {
        return true;
    }

    public boolean canPlace(
        BuildingType type,
        float x,
        float y,
        float rotation,
        Player player,
        CollisionManager collisionManager,
        float mapWidth,
        float mapHeight,
        List<Enemy> enemies
    ) {

        // Solo puede haber un refugio
        if (type == BuildingType.REFUGIO && hasShelter()) {
            return false;
        }

        if (!hasMaterials(type)) {
            return false;
        }

        Building candidate = new Building(x, y, type, rotation);

        // Caja que contiene a la estructura (si esta rotada es algo mas grande)
        Rectangle bounds = candidate.getBounds();

        if (
            bounds.x < 0
                || bounds.y < 0
                || bounds.x + bounds.width > mapWidth
                || bounds.y + bounds.height > mapHeight
        ) {
            return false;
        }

        if (!collisionManager.canMoveTo(bounds.x, bounds.y, bounds.width, bounds.height)) {
            return false;
        }

        // Contra las demas estructuras (colision exacta)
        for (Building building : buildings) {
            if (building.overlaps(candidate)) {
                return false;
            }
        }

        // Las estructuras solidas no pueden quedar encima del jugador
        if (
            type.blocksPlayer()
                &&
                candidate.overlaps(new Rectangle(player.getX(), player.getY(), 50, 50))
        ) {
            return false;
        }

        // Ni encima de un enemigo (quedaria atrapado)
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

            if (candidate.overlaps(enemyArea)) {
                return false;
            }
        }

        return true;
    }

    public boolean build(
        BuildingType type,
        float x,
        float y,
        float rotation,
        Player player,
        CollisionManager collisionManager,
        float mapWidth,
        float mapHeight,
        List<Enemy> enemies
    ) {

        if (!canPlace(type, x, y, rotation, player, collisionManager, mapWidth, mapHeight, enemies)) {
            System.out.println("No se puede construir aqui");
            return false;
        }

        // TODO (inventario de Pavon): descontar materiales

        buildings.add(new Building(x, y, type, rotation));

        System.out.println("Estructura construida: " + type.getDisplayName());

        return true;
    }

    public Building getBuildingAt(float px, float py) {

        for (Building building : buildings) {
            if (building.contains(px, py)) {
                return building;
            }
        }

        return null;
    }

    public boolean demolish(Building building) {

        if (!buildings.remove(building)) {
            return false;
        }

        // TODO (inventario de Pavon): devolver REFUND_FRACTION de los materiales
        System.out.println(
            "Estructura demolida: " + building.getType().getDisplayName()
                + " (devuelve " + (int) (REFUND_FRACTION * 100)
                + "% de los materiales cuando exista el inventario)"
        );

        return true;
    }

    // =========================================================
    // COLISIONES
    // =========================================================

    public boolean canBuildAt(float x, float y, float width, float height) {

        Rectangle area = new Rectangle(x, y, width, height);

        for (Building building : buildings) {
            if (building.overlaps(area)) {
                return false;
            }
        }

        return true;
    }

    // Jugador y flechas: los muros son intangibles
    public boolean canMoveTo(float x, float y, float width, float height) {

        Rectangle area = new Rectangle(x, y, width, height);

        for (Building building : buildings) {

            if (!building.getType().blocksPlayer()) {
                continue;
            }

            if (building.overlaps(area)) {
                return false;
            }
        }

        return true;
    }

    // Enemigos: bloquean todas las estructuras, incluidos los muros
    public boolean canEnemyMoveTo(float x, float y, float width, float height) {

        Rectangle area = new Rectangle(x, y, width, height);

        for (Building building : buildings) {
            if (building.overlaps(area)) {
                return false;
            }
        }

        return true;
    }

    // Muro que tiene un enemigo justo delante (en su direccion de movimiento)
    public Building findWallInFront(
        float x,
        float y,
        float width,
        float height,
        float directionX,
        float directionY
    ) {

        Rectangle probe = new Rectangle(
            x + directionX * WALL_PROBE_DISTANCE,
            y + directionY * WALL_PROBE_DISTANCE,
            width,
            height
        );

        for (Building building : buildings) {

            if (building.getType() != BuildingType.MURO) {
                continue;
            }

            if (building.overlaps(probe)) {
                return building;
            }
        }

        return null;
    }

    // =========================================================
    // MUROS: dano pasivo a enemigos y eliminacion de muros rotos
    // =========================================================

    /**
     * @return enemigos que murieron por el dano pasivo de un muro
     */
    public List<Enemy> updateWalls(float delta, List<Enemy> enemies) {

        List<Enemy> killed = new ArrayList<>();

        Iterator<Building> iterator = buildings.iterator();

        while (iterator.hasNext()) {

            Building wall = iterator.next();

            if (wall.getType() != BuildingType.MURO) {
                continue;
            }

            if (wall.isDestroyed()) {
                iterator.remove();
                System.out.println("Un muro fue destruido");
                continue;
            }

            List<Enemy> touching = new ArrayList<>();

            for (Enemy enemy : enemies) {

                if (enemy == null || !enemy.isAlive()) {
                    continue;
                }

                // El enemigo "toca" el muro si esta a WALL_TOUCH_MARGIN o menos
                Rectangle enemyZone = new Rectangle(
                    enemy.getX() - WALL_TOUCH_MARGIN,
                    enemy.getY() - WALL_TOUCH_MARGIN,
                    enemy.getWidth() + WALL_TOUCH_MARGIN * 2,
                    enemy.getHeight() + WALL_TOUCH_MARGIN * 2
                );

                if (wall.overlaps(enemyZone)) {
                    touching.add(enemy);
                }
            }

            if (touching.isEmpty()) {
                wall.setTickTimer(0f);
                continue;
            }

            wall.setTickTimer(wall.getTickTimer() + delta);

            if (wall.getTickTimer() >= WALL_TICK_SECONDS) {

                wall.setTickTimer(0f);

                for (Enemy enemy : touching) {

                    enemy.takePassiveDamage(WALL_PASSIVE_DAMAGE);

                    if (!enemy.isAlive()) {
                        killed.add(enemy);
                    }
                }
            }
        }

        return killed;
    }

    // =========================================================
    // REFUGIO Y FOGATA
    // =========================================================

    /**
     * true si el punto (px, py) esta a menos de "radius" del centro de
     * algun REFUGIO construido (se usa para saber si el jugador esta en la base).
     */
    public boolean isNearShelter(float px, float py, float radius) {
        return isNear(BuildingType.REFUGIO, px, py, radius);
    }

    public boolean isNearFire(float px, float py, float radius) {
        return isNear(BuildingType.FOGATA, px, py, radius);
    }

    private boolean isNear(BuildingType type, float px, float py, float radius) {

        for (Building building : buildings) {

            if (building.getType() != type) {
                continue;
            }

            float centerX = building.getX() + building.getWidth() / 2f;
            float centerY = building.getY() + building.getHeight() / 2f;

            float dx = px - centerX;
            float dy = py - centerY;

            if (dx * dx + dy * dy <= radius * radius) {
                return true;
            }
        }

        return false;
    }

    // Posicion del refugio (centro) para volver a la base; null si no hay
    public float[] getShelterCenter() {

        for (Building building : buildings) {

            if (building.getType() == BuildingType.REFUGIO) {
                return new float[] {
                    building.getX() + building.getWidth() / 2f,
                    building.getY() + building.getHeight() / 2f
                };
            }
        }

        return null;
    }
}
