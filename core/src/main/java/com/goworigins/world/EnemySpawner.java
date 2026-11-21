package com.goworigins.world;

import com.badlogic.gdx.math.Rectangle;
import com.goworigins.building.BuildingSystem;
import com.goworigins.collision.CollisionManager;
import com.goworigins.enemy.Aparicion;
import com.goworigins.enemy.Draugr;
import com.goworigins.enemy.Enemy;
import com.goworigins.enemy.Pesadilla;
import com.goworigins.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Aparicion y reaparicion de enemigos por zona.
 * Solo decide cuando y donde; el GameScreen crea el enemigo.
 */
public class EnemySpawner {

    // ===================== AJUSTES (provisorios) =====================
    private static final float RESPAWN_SECONDS = 45f;        // por cada enemigo que falta
    private static final float MIN_PLAYER_DISTANCE = 450f;   // no aparecen encima del jugador
    private static final int MAX_TRIES = 40;
    // =================================================================

    public static class Request {

        public final EnemyKind kind;
        public final float x;
        public final float y;
        public final String zone;

        Request(EnemyKind kind, float x, float y, String zone) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.zone = zone;
        }
    }

    private static class Rule {

        final String zoneKey;
        final EnemyKind kind;
        final int max;
        float timer = RESPAWN_SECONDS;

        Rule(String zoneKey, EnemyKind kind, int max) {
            this.zoneKey = zoneKey;
            this.kind = kind;
            this.max = max;
        }
    }

    private final List<Rule> rules = new ArrayList<>();

    private final ZoneManager zones;
    private final CollisionManager collisionManager;
    private final BuildingSystem buildingSystem;
    private final Random random = new Random();

    public EnemySpawner(
        ZoneManager zones,
        CollisionManager collisionManager,
        BuildingSystem buildingSystem
    ) {
        this.zones = zones;
        this.collisionManager = collisionManager;
        this.buildingSystem = buildingSystem;

        // Que enemigos hay en cada zona (la Base no tiene)
        rules.add(new Rule("bosque", EnemyKind.DRAUGR, 4));

        rules.add(new Rule("cuevas", EnemyKind.DRAUGR, 3));
        rules.add(new Rule("cuevas", EnemyKind.PESADILLA, 2));

        rules.add(new Rule("ruinas", EnemyKind.APARICION, 1));
        rules.add(new Rule("ruinas", EnemyKind.DRAUGR, 2));
        rules.add(new Rule("ruinas", EnemyKind.PESADILLA, 1));
    }

    public static EnemyKind kindOf(Enemy enemy) {

        if (enemy instanceof Draugr) {
            return EnemyKind.DRAUGR;
        }

        if (enemy instanceof Pesadilla) {
            return EnemyKind.PESADILLA;
        }

        if (enemy instanceof Aparicion) {
            return EnemyKind.APARICION;
        }

        return null;
    }

    private static float widthOf(EnemyKind kind) {
        return kind == EnemyKind.APARICION ? 60 : 50;
    }

    private static float heightOf(EnemyKind kind) {
        return kind == EnemyKind.APARICION ? 90 : 50;
    }

    // Llena todas las zonas hasta su maximo (al empezar la partida)
    public List<Request> initialFill(Player player, List<Enemy> enemies) {

        List<Request> requests = new ArrayList<>();

        for (Rule rule : rules) {

            int missing = rule.max - countAlive(rule, enemies, requests);

            for (int i = 0; i < missing; i++) {

                Request request = trySpawn(rule, player, enemies, requests);

                if (request != null) {
                    requests.add(request);
                }
            }

            rule.timer = 0f;
        }

        return requests;
    }

    // Reaparicion: cada RESPAWN_SECONDS vuelve a aparecer un enemigo que falte
    public List<Request> update(float delta, Player player, List<Enemy> enemies) {

        List<Request> requests = new ArrayList<>();

        for (Rule rule : rules) {

            if (countAlive(rule, enemies, requests) >= rule.max) {
                rule.timer = 0f;
                continue;
            }

            rule.timer += delta;

            if (rule.timer >= RESPAWN_SECONDS) {

                Request request = trySpawn(rule, player, enemies, requests);

                if (request != null) {
                    requests.add(request);
                    rule.timer = 0f;
                }
            }
        }

        return requests;
    }

    private int countAlive(Rule rule, List<Enemy> enemies, List<Request> pending) {

        int count = 0;

        for (Enemy enemy : enemies) {

            if (
                enemy.isAlive()
                    &&
                    kindOf(enemy) == rule.kind
                    &&
                    rule.zoneKey.equals(Zone.normalize(enemy.getZone()))
            ) {
                count++;
            }
        }

        for (Request request : pending) {

            if (request.kind == rule.kind && rule.zoneKey.equals(Zone.normalize(request.zone))) {
                count++;
            }
        }

        return count;
    }

    private Request trySpawn(
        Rule rule,
        Player player,
        List<Enemy> enemies,
        List<Request> pending
    ) {

        List<Zone> candidates = zones.getByName(rule.zoneKey);

        if (candidates.isEmpty()) {
            return null;
        }

        float width = widthOf(rule.kind);
        float height = heightOf(rule.kind);

        for (int attempt = 0; attempt < MAX_TRIES; attempt++) {

            Zone zone = candidates.get(random.nextInt(candidates.size()));
            Rectangle area = zone.getArea();

            if (area.width <= width || area.height <= height) {
                continue;
            }

            float x = area.x + random.nextFloat() * (area.width - width);
            float y = area.y + random.nextFloat() * (area.height - height);

            float dx = (x + width / 2f) - (player.getX() + 25);
            float dy = (y + height / 2f) - (player.getY() + 25);

            if (dx * dx + dy * dy < MIN_PLAYER_DISTANCE * MIN_PLAYER_DISTANCE) {
                continue;
            }

            if (
                !collisionManager.canMoveTo(x, y, width, height)
                    ||
                    !buildingSystem.canEnemyMoveTo(x, y, width, height)
            ) {
                continue;
            }

            if (overlapsOthers(x, y, width, height, enemies, pending)) {
                continue;
            }

            return new Request(rule.kind, x, y, zone.getName());
        }

        return null;
    }

    private boolean overlapsOthers(
        float x,
        float y,
        float width,
        float height,
        List<Enemy> enemies,
        List<Request> pending
    ) {

        Rectangle area = new Rectangle(x, y, width, height);

        for (Enemy enemy : enemies) {

            if (
                enemy.isAlive()
                    &&
                    area.overlaps(new Rectangle(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight()))
            ) {
                return true;
            }
        }

        for (Request request : pending) {

            if (area.overlaps(new Rectangle(
                request.x,
                request.y,
                widthOf(request.kind),
                heightOf(request.kind)
            ))) {
                return true;
            }
        }

        return false;
    }
}
