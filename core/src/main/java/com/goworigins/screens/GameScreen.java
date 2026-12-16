package com.goworigins.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import com.goworigins.animation.AnimationState;
import com.goworigins.hud.CursorMira;
import com.goworigins.building.BuildingType;
import com.goworigins.player.Stamina;
import com.goworigins.render.SpriteEnemyRenderer;
import com.goworigins.resources.ResourceLoader;
import com.goworigins.world.EnemySpawner;
import com.goworigins.world.Zone;
import com.goworigins.world.ZoneManager;
import com.goworigins.hud.BuildMenu;
import com.goworigins.combat.BarraEspecial;
import com.goworigins.combat.LluviaDeFlechas;
import com.goworigins.combat.Proyectil;
import com.goworigins.player.CharacterType;
import com.goworigins.render.ArrowRenderer;
import com.goworigins.animation.PlayerAnimations;
import com.goworigins.audio.AudioManager;
import com.goworigins.building.Building;
import com.goworigins.building.BuildingSystem;
import com.goworigins.enemy.*;
import com.goworigins.render.BuildingRenderer;
import com.goworigins.render.PlayerRenderer;
import com.goworigins.render.ResourceRenderer;
import com.goworigins.render.PesadillaRenderer;
import com.goworigins.collision.CollisionManager;
import com.goworigins.combat.CombatSystem;
import com.goworigins.hud.GameHUD;
import com.goworigins.input.GameInput;
import com.goworigins.player.Player;
import com.goworigins.resources.ResourceManager;
import com.goworigins.resources.ResourceNode;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.EnumMap;
import java.util.Iterator;

public class GameScreen implements Screen {

    private final Game game;

    private GameInput gameInput;
    private Player player;

    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private Viewport viewport;

    private final float cameraSpeed = 300f;
    private final float cameraMargin = 150f;

    private PlayerRenderer playerRenderer;
    private PesadillaRenderer pesadillaRenderer;
    private ResourceRenderer resourceRenderer;
    private SpriteBatch batch;
    private ArrowRenderer arrowRenderer;
    private BitmapFont hudFont;
    private CursorMira cursorMira;

    // Construccion
    private final BuildMenu buildMenu = new BuildMenu();
    private float fireHealAccumulator = 0f;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;

    private CollisionManager collisionManager;

    private static final float MAP_WIDTH = 6144f;
    private static final float MAP_HEIGHT = 2816f;
    private static final float PLAYER_SIZE = 50f;

    // Radio (desde el centro del refugio) dentro del cual se puede cambiar de personaje
    private static final float BASE_RADIUS = 300f;

    // Eliminaciones necesarias para llenar la barra de Laufey (provisorio)
    private static final int LAUFEY_SPECIAL_KILLS = 5;

    private CombatSystem combatSystem;

    private final List<Enemy> enemies = new ArrayList<>();
    private final Map<Draugr, DraugrAI> draugrAIs = new HashMap<>();
    private final Map<Pesadilla, PesadillaAI> pesadillas = new HashMap<>();
    private final Map<Aparicion, AparicionAI> aparicionAIs = new HashMap<>();
    private final Map<Troll, TrollAI> trollAIs = new HashMap<>();

    // Zonas del mapa (capa "Zonas" de Tiled) y aparicion de enemigos por zona
    private ZoneManager zoneManager;
    private EnemySpawner enemySpawner;
    private SpriteEnemyRenderer spriteEnemyRenderer;

    // Correr
    private final Stamina stamina = new Stamina();
    private static final float RUN_MULTIPLIER = 2f;

    // Musica de combate
    private float combatTimer = 0f;
    private static final float COMBAT_EXIT_DELAY = 3f;

    // Los enemigos muertos desaparecen despues de este tiempo
    private static final float DEAD_ENEMY_REMOVE_SECONDS = 10f;

    private float facingX = 0;
    private float facingY = -1;

    private GameHUD gameHUD;
    private OrthographicCamera hudCamera;

    private BuildingSystem buildingSystem;
    private ResourceManager resourceManager;
    private BuildingRenderer buildingRenderer;
    private PlayerAnimations playerAnimations;

    private AudioManager audioManager;

    // Laufey: animaciones cacheadas, barra del especial y Lluvia de Flechas
    private final Map<CharacterType, PlayerAnimations> animationsCache =
        new EnumMap<>(CharacterType.class);
    private final BarraEspecial barraLaufey = new BarraEspecial(LAUFEY_SPECIAL_KILLS);
    private final LluviaDeFlechas lluvia = new LluviaDeFlechas();

    private float deathTimer = 0f;
    private static final float DEATH_SCREEN_DELAY = 1.5f;


    public GameScreen(Game game, CharacterType startingCharacter) {

        this.game = game;

        // =====================================================
        // INPUT
        // =====================================================

        gameInput = new GameInput();

        // =====================================================
        // RENDERIZADO
        // =====================================================

        batch = new SpriteBatch();

        shapeRenderer = new ShapeRenderer();

        gameHUD = new GameHUD(shapeRenderer);

        playerRenderer = new PlayerRenderer(
            shapeRenderer,
            batch
        );

        pesadillaRenderer = new PesadillaRenderer(batch);
        spriteEnemyRenderer = new SpriteEnemyRenderer(batch);
        arrowRenderer = new ArrowRenderer(batch);
        hudFont = new BitmapFont();
        cursorMira = new CursorMira();

        // =====================================================
        // AUDIO
        // =====================================================

        audioManager = new AudioManager("audio/music/background.mp3");

        // =====================================================
        // MAPA
        // =====================================================

        TmxMapLoader mapLoader = new TmxMapLoader();

        map = mapLoader.load("GoWOriginsMap.tmx");

        mapRenderer = new OrthogonalTiledMapRenderer(map);

        collisionManager = new CollisionManager(map);

        // =====================================================
        // CÁMARA
        // =====================================================

        camera = new OrthographicCamera();

        viewport = new FitViewport(
            800,
            600,
            camera
        );

        hudCamera = new OrthographicCamera();

        hudCamera.setToOrtho(
            false,
            800,
            600
        );

        hudCamera.update();

        camera.position.set(
            viewport.getWorldWidth() / 2f,
            viewport.getWorldHeight() / 2f,
            0
        );

        camera.update();

        // =====================================================
        // JUGADOR
        // =====================================================

        player = new Player(
            400,
            300,
            200,
            startingCharacter
        );

        playerAnimations = getAnimations(startingCharacter);

        playerRenderer.setAnimations(
            playerAnimations
        );

        // =====================================================
        // SISTEMAS
        // =====================================================

        combatSystem = new CombatSystem();
        combatSystem.setCharacter(startingCharacter);

        buildingSystem = new BuildingSystem();
        resourceRenderer = new ResourceRenderer();
        resourceManager = new ResourceManager();

        // Los recursos salen de la capa "Recursos" de Tiled; si no existe, 3 de prueba
        if (ResourceLoader.load(map, resourceManager) == 0) {
            resourceManager.agregarNodo(new ResourceNode(ResourceNode.ResourceType.ARBOL, 500, 300, 64, 64, 10, 2));
            resourceManager.agregarNodo(new ResourceNode(ResourceNode.ResourceType.ROCA, 800, 300, 64, 64, 8, 2));
            resourceManager.agregarNodo(new ResourceNode(ResourceNode.ResourceType.MINERAL, 1100, 300, 64, 64, 6, 1));
        }

        buildingRenderer = new BuildingRenderer(batch);
        // =====================================================
        // ENEMIGO
        // =====================================================

        // Con zonas en el mapa: aparicion y reaparicion por zona.
        // Sin zonas: los enemigos de prueba alrededor del jugador, como antes.
        zoneManager = new ZoneManager(map);

        if (zoneManager.isEmpty()) {

            spawnEnemies();

        } else {

            enemySpawner = new EnemySpawner(zoneManager, collisionManager, buildingSystem);

            for (EnemySpawner.Request request : enemySpawner.initialFill(player, enemies)) {
                spawnFromRequest(request);
            }

            System.out.println("Enemigos generados por zona: " + enemies.size());
        }
    }
    private void spawnEnemies() {

        int enemiesToSpawn = 10;

        int[] radii = {220, 250, 280, 290};

        for (int radius : radii) {

            if (enemies.size() >= enemiesToSpawn) {
                break;
            }

            for (int i = 0; i < 24 && enemies.size() < enemiesToSpawn; i++) {

                double angle = (2 * Math.PI * i) / 24;

                float spawnX = player.getX() + 25
                    + (float) Math.cos(angle) * radius - 25;

                float spawnY = player.getY() + 25
                    + (float) Math.sin(angle) * radius - 25;

                // Comprobar límites del mapa.
                if (
                    spawnX < 0 ||
                        spawnY < 0 ||
                        spawnX + 50 > MAP_WIDTH ||
                        spawnY + 50 > MAP_HEIGHT
                ) {
                    continue;
                }

                // Comprobar colisiones con el mapa y construcciones.
                if (
                    !collisionManager.canMoveTo(spawnX, spawnY, 50, 50) ||
                        !buildingSystem.canEnemyMoveTo(spawnX, spawnY, 50, 50)
                ) {
                    continue;
                }

                // Evitar que dos enemigos aparezcan superpuestos.
                boolean overlaps = false;

                for (Enemy existing : enemies) {

                    float dx = existing.getCenterX() - (spawnX + 25);
                    float dy = existing.getCenterY() - (spawnY + 25);

                    if (Math.sqrt(dx * dx + dy * dy) < 55) {
                        overlaps = true;
                        break;
                    }
                }

                if (overlaps) {
                    continue;
                }

                Draugr newEnemy = new Draugr(
                    spawnX,
                    spawnY,
                    100,
                    EnemyType.COMMON
                );

                enemies.add(newEnemy);

                draugrAIs.put(newEnemy, new DraugrAI(collisionManager, buildingSystem));
            }
        }

        // Generar una Pesadilla cerca del jugador.
        float pesadillaX = player.getX() + 300;
        float pesadillaY = player.getY() + 150;

        Pesadilla pesadilla = new Pesadilla(
            pesadillaX,
            pesadillaY,
            60
        );

        enemies.add(pesadilla);
        pesadillas.put(pesadilla, new PesadillaAI());

        System.out.println("Enemigos generados: " + enemies.size());
    }
    // =========================================================
    // ENEMIGOS: creacion, jefe, invocacion y limpieza
    // =========================================================

    private void spawnFromRequest(EnemySpawner.Request request) {

        Enemy enemy;

        switch (request.kind) {

            case DRAUGR: {
                Draugr draugr = new Draugr(request.x, request.y, 100, EnemyType.COMMON);
                draugrAIs.put(draugr, new DraugrAI(collisionManager, buildingSystem));
                enemy = draugr;
                break;
            }

            case PESADILLA: {
                Pesadilla pesadilla = new Pesadilla(request.x, request.y, 60);
                pesadillas.put(pesadilla, new PesadillaAI());
                enemy = pesadilla;
                break;
            }

            default: {
                Aparicion aparicion = new Aparicion(request.x, request.y);
                aparicionAIs.put(aparicion, new AparicionAI());
                enemy = aparicion;
                break;
            }
        }

        enemy.setZone(request.zone);
        enemies.add(enemy);
    }

    // Pesadillas invocadas por una Aparicion (no pertenecen a ninguna zona)
    private void spawnPesadilla(float x, float y) {

        Pesadilla pesadilla = new Pesadilla(x, y, 60);

        pesadillas.put(pesadilla, new PesadillaAI());
        enemies.add(pesadilla);
    }

    private void summonPesadillas(Aparicion aparicion) {

        int alive = 0;

        for (Enemy enemy : enemies) {
            if (enemy instanceof Pesadilla && enemy.isAlive()) {
                alive++;
            }
        }

        // Tope de Pesadillas vivas para que no se llene el mapa
        if (alive >= 8) {
            return;
        }

        spawnPesadilla(aparicion.getCenterX() - 90, aparicion.getY());
        spawnPesadilla(aparicion.getCenterX() + 60, aparicion.getY());
    }

    /**
     * Aparece el Troll (jefe final). Hay que llamarlo cuando se bendicen todos los
     * arboles sagrados y se completa la barrera (progresion principal).
     * Aparece en la zona "Jefe" del mapa; si no existe, a 500 px del jugador.
     */
    public void spawnBoss() {

        for (Enemy enemy : enemies) {
            if (enemy instanceof Troll) {
                return;   // ya hay un jefe
            }
        }

        float x = player.getX() + 500;
        float y = player.getY();

        java.util.List<Zone> bossZones = zoneManager.getByName("Jefe");

        if (!bossZones.isEmpty()) {
            Zone zone = bossZones.get(0);
            x = zone.getCenterX() - 50;
            y = zone.getCenterY() - 40;
        }

        Troll troll = new Troll(x, y);

        trollAIs.put(troll, new TrollAI(collisionManager, buildingSystem));
        enemies.add(troll);

        System.out.println("¡Apareció el Troll!");
    }

    private Troll findBoss() {

        for (Enemy enemy : enemies) {
            if (enemy instanceof Troll && enemy.isAlive()) {
                return (Troll) enemy;
            }
        }

        return null;
    }

    // Quita enemigos que llevan mucho muertos y libera sus texturas
    private void cleanupEnemies(float delta) {

        Iterator<Enemy> iterator = enemies.iterator();

        while (iterator.hasNext()) {

            Enemy enemy = iterator.next();

            if (enemy.isAlive() || enemy instanceof Troll) {
                continue;   // el cuerpo del jefe queda
            }

            enemy.addDeadTime(delta);

            if (enemy.getDeadTime() < DEAD_ENEMY_REMOVE_SECONDS) {
                continue;
            }

            if (enemy instanceof Draugr) {
                ((Draugr) enemy).dispose();
                draugrAIs.remove(enemy);
            } else if (enemy instanceof Pesadilla) {
                ((Pesadilla) enemy).dispose();
                pesadillas.remove(enemy);
            } else if (enemy instanceof Aparicion) {
                ((Aparicion) enemy).dispose();
                aparicionAIs.remove(enemy);
            }

            iterator.remove();
        }
    }

    // true si algun enemigo vivo esta persiguiendo / atacando al jugador
    private boolean isInCombat() {

        if (!player.isAlive()) {
            return false;
        }

        for (Map.Entry<Draugr, DraugrAI> entry : draugrAIs.entrySet()) {

            EnemyState state = entry.getValue().getCurrentState();

            if (
                entry.getKey().isAlive()
                    &&
                    (state == EnemyState.CHASE || state == EnemyState.ATTACK)
            ) {
                return true;
            }
        }

        for (Map.Entry<Pesadilla, PesadillaAI> entry : pesadillas.entrySet()) {
            if (entry.getKey().isAlive() && entry.getValue().isEngaged()) {
                return true;
            }
        }

        for (Map.Entry<Aparicion, AparicionAI> entry : aparicionAIs.entrySet()) {
            if (entry.getKey().isAlive() && entry.getValue().isEngaged()) {
                return true;
            }
        }

        for (Map.Entry<Troll, TrollAI> entry : trollAIs.entrySet()) {
            if (entry.getKey().isAlive() && entry.getValue().isEngaged()) {
                return true;
            }
        }

        return false;
    }

    // Las animaciones de cada personaje se cargan una sola vez
    private PlayerAnimations getAnimations(CharacterType type) {

        PlayerAnimations animations = animationsCache.get(type);

        if (animations == null) {
            animations = new PlayerAnimations(type);
            animationsCache.put(type, animations);
        }

        return animations;
    }

    public CharacterType getCurrentCharacter() {
        return player.getType();
    }

    // La usa la pantalla de seleccion (TAB cerca del refugio)
    public void changeCharacter(CharacterType next) {

        if (next == player.getType()) {
            return;
        }

        player.setType(next);

        playerAnimations = getAnimations(next);
        playerAnimations.setState(AnimationState.IDLE);
        playerRenderer.setAnimations(playerAnimations);

        combatSystem.setCharacter(next);

        System.out.println("Personaje: " + next.getDisplayName());
    }

    private void registerLaufeyKill() {

        // Las eliminaciones hechas durante la Lluvia de Flechas no cuentan
        if (lluvia.isActive() || player.getType() != CharacterType.LAUFEY) {
            return;
        }

        barraLaufey.addKill();
    }

    private void tryStartLluvia() {

        if (!player.isAlive() || lluvia.isActive()) {
            return;
        }

        if (!barraLaufey.isFull()) {
            System.out.println("La barra del ataque especial no esta completa");
            return;
        }

        barraLaufey.consume();

        lluvia.start(
            playerAnimations.getJumpAnimation(),
            playerAnimations.getSpinAnimation()
        );
    }

    // Posicion del mouse en el mundo. Como se renderiza con el viewport de
    // pantalla completa, se desproyecta con las dimensiones de la ventana.
    private Vector2 getMouseWorld() {

        Vector3 mouse = camera.unproject(
            new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0),
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        return new Vector2(mouse.x, mouse.y);
    }

    // Posicion del mouse en coordenadas del HUD (800x600)
    private Vector2 getMouseHud() {

        Vector3 mouse = hudCamera.unproject(
            new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0),
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        return new Vector2(mouse.x, mouse.y);
    }

    // Click izquierdo mientras el menu de construccion esta activo
    private void handleBuildClick() {

        switch (buildMenu.getMode()) {

            case MENU: {
                Vector2 hud = getMouseHud();
                buildMenu.clickMenu(hud.x, hud.y);
                break;
            }

            case PLACING: {
                BuildingType type = buildMenu.getSelectedType();
                Vector2 mouse = getMouseWorld();

                float x = mouse.x - type.getWidth() / 2f;
                float y = mouse.y - type.getHeight() / 2f;

                boolean built = buildingSystem.build(
                    type,
                    x,
                    y,
                    buildMenu.getPlacementRotation(),
                    player,
                    collisionManager,
                    MAP_WIDTH,
                    MAP_HEIGHT,
                    enemies
                );

                if (built) {

                    audioManager.playBuildSound();

                    // El refugio es unico: despues de construirlo se cierra el modo
                    if (type == BuildingType.REFUGIO) {
                        buildMenu.close();
                    }
                }
                break;
            }

            case DEMOLISH: {
                Vector2 mouse = getMouseWorld();
                Building target = buildingSystem.getBuildingAt(mouse.x, mouse.y);

                if (target != null) {
                    buildingSystem.demolish(target);
                }
                break;
            }

            default:
                break;
        }
    }

    // Al morir, el personaje vuelve a la base con la vida completa
    private void respawnAtBase() {

        float x = 400;
        float y = 300;

        float[] shelter = buildingSystem.getShelterCenter();

        if (shelter != null) {

            // Justo debajo del refugio (el refugio es solido)
            float candidateX = shelter[0] - PLAYER_SIZE / 2f;
            float candidateY = shelter[1]
                - BuildingType.REFUGIO.getHeight() / 2f
                - PLAYER_SIZE
                - 20;

            if (
                candidateY >= 0
                    &&
                    collisionManager.canMoveTo(candidateX, candidateY, 50, 50)
                    &&
                    buildingSystem.canMoveTo(candidateX, candidateY, 50, 50)
            ) {
                x = candidateX;
                y = candidateY;
            }
        }

        player.setPosition(x, y);
        player.revive();

        playerAnimations.setState(AnimationState.IDLE);

        lluvia.cancel();
        buildMenu.close();
        deathTimer = 0f;

        // La camara salta a la base
        float halfWidth = viewport.getWorldWidth() / 2f;
        float halfHeight = viewport.getWorldHeight() / 2f;

        camera.position.x = Math.max(halfWidth, Math.min(x + PLAYER_SIZE / 2f, MAP_WIDTH - halfWidth));
        camera.position.y = Math.max(halfHeight, Math.min(y + PLAYER_SIZE / 2f, MAP_HEIGHT - halfHeight));
        camera.update();

        // TODO (inventario de Pavon): perder una parte de lo recolectado
        System.out.println("Volviste a la base (pendiente: perder parte de lo recolectado)");
    }

    /**
     * Direccion normalizada desde el centro del jugador hacia el cursor.
     * Como se renderiza con el viewport de pantalla completa, se desproyecta
     * con las dimensiones de la ventana.
     */
    private Vector2 getAimDirection() {

        Vector2 mouse = getMouseWorld();

        float dx = mouse.x - (player.getX() + PLAYER_SIZE / 2f);
        float dy = mouse.y - (player.getY() + PLAYER_SIZE / 2f);

        float length = (float) Math.sqrt(dx * dx + dy * dy);

        if (length < 0.001f) {
            return new Vector2(facingX, facingY);
        }

        return new Vector2(dx / length, dy / length);
    }

    @Override
    public void show() {

        gameInput.stopAiming();
        cursorMira.setVisible(false);

        Gdx.input.setInputProcessor(
            gameInput
        );
    }

    @Override
    public void render(float delta) {

        // =====================================================
        // PAUSA
        // =====================================================

        // Mapa completo (M)
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {

            game.setScreen(new MapScreen(
                game,
                this,
                MAP_WIDTH,
                MAP_HEIGHT,
                player.getX(),
                player.getY(),
                zoneManager.getZones(),
                buildingSystem.getShelterCenter()
            ));

            return;
        }

        boolean escapeUsedByBuilder = false;

        if (
            Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                &&
                buildMenu.isActive()
        ) {
            buildMenu.close();
            escapeUsedByBuilder = true;
        }

        if (
            !escapeUsedByBuilder
                &&
                Gdx.input.isKeyJustPressed(
                    Input.Keys.ESCAPE
                )
        ) {

            game.setScreen(
                new PauseScreen(
                    game,
                    this
                )
            );

            return;
        }

        // =====================================================
        // MOVIMIENTO
        // =====================================================

        float movementX = 0;
        float movementY = 0;

        // Lluvia de Flechas (Laufey)
        if (!player.isAlive()) {
            lluvia.cancel();
        }

        lluvia.update(delta, player, combatSystem);

        boolean specialActive = lluvia.isActive();

        // Laufey apuntando (click derecho mantenido): se queda quieta
        boolean aimLocked =
            player.getType() == CharacterType.LAUFEY
                &&
                gameInput.isAiming()
                &&
                !buildMenu.isActive();

        // Ira Espartana: Kratos usa sus sprites de ira mientras dura
        playerAnimations.setRageMode(
            player.getType() == CharacterType.KRATOS && combatSystem.isRageActive()
        );

        // Mientras se activa la ira (animacion rage.png) no se puede mover ni atacar
        boolean rageActivating =
            playerAnimations.getCurrentState() == AnimationState.RAGE_ACTIVATE;

        // DEBUG (borrar mas adelante): F1 llena la barra de Laufey
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            barraLaufey.fill();
        }

        // DEBUG (borrar mas adelante): F2 hace aparecer al Troll
        if (Gdx.input.isKeyJustPressed(Input.Keys.F2)) {
            spawnBoss();
        }

        if (player.isAlive() && !specialActive && !aimLocked && !rageActivating) {

            if (gameInput.isLeft()) {
                movementX -= player.getSpeed();
            }

            if (gameInput.isRight()) {
                movementX += player.getSpeed();
            }

            if (gameInput.isDown()) {
                movementY -= player.getSpeed();
            }

            if (gameInput.isUp()) {
                movementY += player.getSpeed();
            }
        }

        // =====================================================
        // CORRER (Ctrl izquierdo, gasta resistencia)
        // =====================================================

        boolean moving = movementX != 0 || movementY != 0;

        boolean running =
            moving
                && gameInput.isRunHeld()
                && stamina.canRun()
                && !aimLocked
                && !specialActive
                && !rageActivating;

        float speedMultiplier = running ? RUN_MULTIPLIER : 1f;

        stamina.update(
            delta,
            running,
            !moving,
            buildingSystem.isNearFire(
                player.getX() + PLAYER_SIZE / 2f,
                player.getY() + PLAYER_SIZE / 2f,
                BuildingSystem.FIRE_HEAL_RADIUS
            )
        );

        // =====================================================
        // ANIMACIÓN DE MOVIMIENTO
        // =====================================================

        if (!player.isAlive()) {

            playerAnimations.setState(
                AnimationState.DEATH
            );

        } else if (!specialActive) {

            if (
                playerAnimations.getCurrentState()
                    != AnimationState.ATTACK
                    &&
                    playerAnimations.getCurrentState()
                        != AnimationState.DAMAGE
                    &&
                    playerAnimations.getCurrentState()
                        != AnimationState.RAGE_ACTIVATE
            ) {

                if (aimLocked) {

                    playerAnimations.setState(
                        AnimationState.AIM
                    );

                } else if (running) {

                    playerAnimations.setState(
                        AnimationState.RUN
                    );

                } else if (
                    movementX != 0
                        ||
                        movementY != 0
                ) {

                    playerAnimations.setState(
                        AnimationState.WALK
                    );

                } else {

                    playerAnimations.setState(
                        AnimationState.IDLE
                    );
                }
            }

        }

        // =====================================================
        // DIRECCIÓN
        // =====================================================

        float length = (float) Math.sqrt(
            movementX * movementX
                +
                movementY * movementY
        );

        if (length > 0) {

            movementX /= length;
            movementY /= length;

            facingX = movementX;
            facingY = movementY;

            playerRenderer.setFacing(
                facingX
            );
        }

        movementX *= player.getSpeed() * speedMultiplier;
        movementY *= player.getSpeed() * speedMultiplier;

        float deltaX =
            movementX * delta;

        float deltaY =
            movementY * delta;

        // =====================================================
        // MOVIMIENTO HORIZONTAL Y VERTICAL
        // =====================================================

        if (player.isAlive()) {

            float newX =
                player.getX() + deltaX;

            if (
                collisionManager.canMoveTo(
                    newX,
                    player.getY(),
                    50,
                    50
                )
                    &&
                    buildingSystem.canMoveTo(
                        newX,
                        player.getY(),
                        50,
                        50
                    )
            ) {

                player.move(
                    deltaX,
                    0
                );
            }

            float newY =
                player.getY() + deltaY;

            if (
                collisionManager.canMoveTo(
                    player.getX(),
                    newY,
                    50,
                    50
                )
                    &&
                    buildingSystem.canMoveTo(
                        player.getX(),
                        newY,
                        50,
                        50
                    )
            ) {

                player.move(
                    0,
                    deltaY
                );
            }

            // =================================================
            // LÍMITES DEL MAPA
            // =================================================

            float clampedX =
                Math.max(
                    0,
                    Math.min(
                        player.getX(),
                        MAP_WIDTH - PLAYER_SIZE
                    )
                );

            float clampedY =
                Math.max(
                    0,
                    Math.min(
                        player.getY(),
                        MAP_HEIGHT - PLAYER_SIZE
                    )
                );

            player.setPosition(
                clampedX,
                clampedY
            );
        }

        // =====================================================
        // ACTUALIZAR JUGADOR Y ANIMACIONES
        // =====================================================

        player.update(delta);

        playerRenderer.update(delta);

        // =====================================================
        // CONSTRUCCIÓN
        // =====================================================

        boolean buildToggle = gameInput.consumeBuild();
        int numberKey = gameInput.consumeNumberKey();
        int rotationKey = gameInput.consumeRotation();

        if (!player.isAlive() || specialActive) {
            buildMenu.close();
        }

        if (player.isAlive() && !specialActive) {

            if (buildToggle) {
                buildMenu.toggle();
            }

            if (buildMenu.isActive()) {

                if (numberKey > 0) {
                    buildMenu.selectByNumber(numberKey);
                }

                if (rotationKey != 0) {
                    buildMenu.rotate(rotationKey);
                }

                // Mientras se construye, los clicks son de la construccion
                boolean leftClick = gameInput.consumeAttack();
                boolean rightClick = gameInput.consumeRightClick();

                if (rightClick) {
                    buildMenu.close();
                }

                if (leftClick) {
                    handleBuildClick();
                }
            }
        }

        // =====================================================
        // CAMBIO DE PERSONAJE (TAB, solo cerca del refugio)
        // =====================================================

        boolean inBase = buildingSystem.isNearShelter(
            player.getX() + PLAYER_SIZE / 2f,
            player.getY() + PLAYER_SIZE / 2f,
            BASE_RADIUS
        );

        if (gameInput.consumeSwitchCharacter()) {

            if (player.isAlive() && inBase && !specialActive) {
                buildMenu.close();
                game.setScreen(new CharacterSelectScreen(game, this));
                return;
            } else {
                System.out.println("Solo se puede cambiar de personaje cerca del refugio");
            }
        }

        // =====================================================
        // MUROS Y FOGATA
        // =====================================================

        if (!buildingSystem.updateWalls(delta, enemies).isEmpty()) {
            audioManager.playEnemyDeathSound();
        }

        if (
            player.isAlive()
                &&
                buildingSystem.isNearFire(
                    player.getX() + PLAYER_SIZE / 2f,
                    player.getY() + PLAYER_SIZE / 2f,
                    BuildingSystem.FIRE_HEAL_RADIUS
                )
        ) {

            fireHealAccumulator += BuildingSystem.FIRE_HEAL_PER_SECOND * delta;

            int whole = (int) fireHealAccumulator;

            if (whole > 0) {
                player.heal(whole);
                fireHealAccumulator -= whole;
            }

        } else {

            fireHealAccumulator = 0f;
        }

        // =====================================================
        // SISTEMA DE COMBATE E IRA ESPARTANA
        // =====================================================

        combatSystem.update(delta);

        boolean specialRequested = gameInput.consumeRage();

        if (player.isAlive() && specialRequested) {

            if (player.getType() == CharacterType.KRATOS) {

                if (combatSystem.activateRage()) {
                    playerAnimations.setState(AnimationState.RAGE_ACTIVATE);
                }

            } else {
                tryStartLluvia();
            }
        }

        player.setInvulnerable(
            player.getType() == CharacterType.KRATOS
                &&
                combatSystem.isRageActive()
        );

        // Flechas de Laufey: movimiento, choques y dano
        List<Enemy> arrowHits = combatSystem.updateProjectiles(
            delta,
            enemies,
            collisionManager,
            buildingSystem
        );

        for (Enemy hit : arrowHits) {

            audioManager.playEnemyHitSound();

            if (!hit.isAlive()) {
                audioManager.playEnemyDeathSound();
                registerLaufeyKill();
            }
        }

        // =====================================================
        // IA DE LOS ENEMIGOS
        // =====================================================

        List<Aparicion> summonRequests = new ArrayList<>();

        for (Enemy currentEnemy : new ArrayList<>(enemies)) {

            if (currentEnemy instanceof Pesadilla) {

                Pesadilla pesadilla = (Pesadilla) currentEnemy;
                PesadillaAI ai = pesadillas.get(pesadilla);

                if (ai != null) {
                    ai.update(pesadilla, player, delta);
                }

            } else if (currentEnemy instanceof Draugr) {

                Draugr draugr = (Draugr) currentEnemy;
                DraugrAI ai = draugrAIs.get(draugr);

                if (player.isAlive() && ai != null) {
                    ai.update(draugr, player, delta);
                }

                draugr.updateAnimations(delta);

            } else if (currentEnemy instanceof Aparicion) {

                Aparicion aparicion = (Aparicion) currentEnemy;
                AparicionAI ai = aparicionAIs.get(aparicion);

                if (ai != null) {

                    ai.update(aparicion, player, delta);

                    if (ai.consumeSummonRequest()) {
                        summonRequests.add(aparicion);
                    }
                }

            } else if (currentEnemy instanceof Troll) {

                Troll troll = (Troll) currentEnemy;
                TrollAI ai = trollAIs.get(troll);

                if (ai != null) {
                    ai.update(troll, player, delta);
                }
            }
        }

        // Invocaciones (se crean fuera del bucle para no modificar la lista mientras se recorre)
        for (Aparicion summoner : summonRequests) {
            summonPesadillas(summoner);
        }

        summonRequests.clear();

        // Reaparicion por zona y limpieza de enemigos muertos
        if (enemySpawner != null) {

            for (EnemySpawner.Request request : enemySpawner.update(delta, player, enemies)) {
                spawnFromRequest(request);
            }
        }

        cleanupEnemies(delta);

        // Musica: pasa a la de combate mientras algun enemigo te persigue
        if (isInCombat()) {
            combatTimer = COMBAT_EXIT_DELAY;
        } else {
            combatTimer -= delta;
        }

        audioManager.setCombat(combatTimer > 0);
        audioManager.update(delta);

        // =====================================================
        // DAÑO DEL JUGADOR
        // =====================================================

        if (player.consumeDamage()) {

            if (!lluvia.isActive()) {
                playerAnimations.setState(
                    AnimationState.DAMAGE
                );
            }

            audioManager.playPlayerHitSound(player.getType());
            audioManager.playEnemyAttackSound();
        }

        // =====================================================
        // SISTEMA DE COMBATE
        // =====================================================


        // =====================================================
        // AUDIO
        // =====================================================

        if (gameInput.consumeMute()) {

            audioManager.toggleMute();
        }

        if (gameInput.consumeVolumeUp()) {

            audioManager.increaseVolume();
        }

        if (gameInput.consumeVolumeDown()) {

            audioManager.decreaseVolume();
        }

        // =====================================================
        // ATAQUE
        // =====================================================

        boolean attackRequested = gameInput.consumeAttack();

        if (
            player.isAlive()
                &&
                attackRequested
                &&
                !lluvia.isActive()
                &&
                !rageActivating
                &&
                combatSystem.canAttack()
        ) {

            if (player.getType() == CharacterType.LAUFEY) {

                Vector2 aim = getAimDirection();

                // Laufey: solo dispara si mantiene el click derecho (apuntando).
                // Flecha hacia el cursor (360 grados). El sprite NO gira con el
                // cursor, solo con el movimiento.
                if (gameInput.isAiming()) {

                    playerAnimations.setState(
                        AnimationState.ATTACK
                    );

                    audioManager.playAttackSound(player.getType());

                    combatSystem.shoot(
                        player,
                        aim.x,
                        aim.y
                    );
                }

            } else {

                // Kratos: hachazo hacia donde mira (ultima direccion de
                // movimiento), sin depender de la posicion del mouse
                // En ira Kratos encadena los ataques A -> B -> C
                if (combatSystem.isRageActive()) {
                    playerAnimations.nextRageAttack();
                }

                playerAnimations.setState(
                    AnimationState.ATTACK
                );

                audioManager.playAttackSound(player.getType());

                Enemy hitEnemy = combatSystem.attack(
                    player,
                    enemies,
                    facingX,
                    facingY
                );

                ResourceNode collected = resourceManager.recolectarCercano(
                    player,
                    facingX,
                    facingY
                );

                if (collected != null) {

                    System.out.println(
                        "Recurso recolectado: " + collected.getType()
                    );

                    System.out.println(
                        "Cantidad restante: " + collected.getResources()
                    );

                    if (collected.agotado()) {
                        System.out.println("Recurso agotado");
                    }
                }

                if (hitEnemy != null) {

                    audioManager.playEnemyHitSound();

                    if (!hitEnemy.isAlive()) {
                        audioManager.playEnemyDeathSound();
                    }
                }
            }
        }

        // =====================================================
        // CÁMARA
        // =====================================================

        // Al correr la camara tiene que ir mas rapido para no perder al jugador
        float cameraStep =
            Math.max(cameraSpeed, player.getSpeed() * speedMultiplier * 1.2f) * delta;

        float halfWidth =
            viewport.getWorldWidth() / 2f;

        float halfHeight =
            viewport.getWorldHeight() / 2f;

        float cameraLeft =
            camera.position.x - halfWidth;

        float cameraRight =
            camera.position.x + halfWidth;

        float cameraBottom =
            camera.position.y - halfHeight;

        float cameraTop =
            camera.position.y + halfHeight;

        float playerCenterX =
            player.getX() + 25;

        float playerCenterY =
            player.getY() + 25;

        if (
            playerCenterX
                <
                cameraLeft + cameraMargin
        ) {

            camera.position.x -=
                cameraStep;
        }

        if (
            playerCenterX
                >
                cameraRight - cameraMargin
        ) {

            camera.position.x +=
                cameraStep;
        }

        if (
            playerCenterY
                <
                cameraBottom + cameraMargin
        ) {

            camera.position.y -=
                cameraStep;
        }

        if (
            playerCenterY
                >
                cameraTop - cameraMargin
        ) {

            camera.position.y +=
                cameraStep;
        }
        camera.position.x = Math.max(
            halfWidth,
            Math.min(camera.position.x, MAP_WIDTH - halfWidth)
        );

        camera.position.y = Math.max(
            halfHeight,
            Math.min(camera.position.y, MAP_HEIGHT - halfHeight)
        );

        camera.update();

        // =====================================================
        // LIMPIAR PANTALLA
        // =====================================================
        viewport.apply(false);
        Gdx.gl.glViewport(
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        ScreenUtils.clear(
            0.15f,
            0.15f,
            0.2f,
            1f
        );

        // =====================================================
        // MAPA
        // =====================================================

        mapRenderer.setView(camera);

        mapRenderer.render();

        // =====================================================
        // ENEMIGO + ESTRUCTURAS + RECURSOS
        // =====================================================

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        resourceRenderer.render(resourceManager, camera);

        // La matriz de la camara tiene que estar puesta ANTES de dibujar los
        // enemigos; si no, se dibujan con la posicion de camara del frame anterior
        // y "se corren" cuando la pantalla se mueve.
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        // Dibujar las barras de vida de los enemigos.
        for (Enemy currentEnemy : enemies) {

            if (currentEnemy instanceof Pesadilla) {
                spriteEnemyRenderer.render(
                    currentEnemy,
                    ((Pesadilla) currentEnemy).getAnimator(),
                    Color.PINK
                );

            } else if (currentEnemy instanceof Draugr) {
                spriteEnemyRenderer.render(
                    currentEnemy,
                    ((Draugr) currentEnemy).getAnimator(),
                    Color.GRAY
                );

            } else if (currentEnemy instanceof Aparicion) {
                spriteEnemyRenderer.render(
                    currentEnemy,
                    ((Aparicion) currentEnemy).getAnimator(),
                    Color.PURPLE
                );

            } else if (currentEnemy instanceof Troll) {
                spriteEnemyRenderer.render(
                    currentEnemy,
                    ((Troll) currentEnemy).getAnimator(),
                    Color.BROWN
                );
            }
        }
        batch.end();

        batch.begin();

        for (Map.Entry<Pesadilla, PesadillaAI> entry : pesadillas.entrySet()) {

            Pesadilla pesadilla = entry.getKey();
            PesadillaAI pesadillaAI = entry.getValue();

            for (PesadillaProjectile projectile : pesadillaAI.getProjectiles()) {
                pesadillaRenderer.renderProjectile(projectile);
            }
        }

        batch.end();

        // Bolas de magia de la Aparicion
        for (Map.Entry<Aparicion, AparicionAI> entry : aparicionAIs.entrySet()) {

            for (PesadillaProjectile projectile : entry.getValue().getProjectiles()) {

                float ballX = projectile.getX() + projectile.getSize() / 2f;
                float ballY = projectile.getY() + projectile.getSize() / 2f;

                if (projectile.isMoving()) {

                    shapeRenderer.setColor(0.55f, 0.2f, 0.9f, 1f);
                    shapeRenderer.circle(ballX, ballY, 9);

                    shapeRenderer.setColor(0.9f, 0.7f, 1f, 1f);
                    shapeRenderer.circle(ballX, ballY, 4);

                } else if (projectile.isImpacting()) {

                    shapeRenderer.setColor(0.9f, 0.7f, 1f, 0.6f);
                    shapeRenderer.circle(ballX, ballY, 16);
                }
            }
        }

        // Aviso del area de dano que prepara el Troll (pisoton / golpe de pilar)
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        for (Map.Entry<Troll, TrollAI> entry : trollAIs.entrySet()) {

            float radius = entry.getValue().getTelegraphRadius();

            if (radius > 0 && entry.getKey().isAlive()) {

                shapeRenderer.setColor(1f, 0.1f, 0.1f, 0.28f);
                shapeRenderer.circle(
                    entry.getKey().getCenterX(),
                    entry.getKey().getY() + entry.getKey().getHeight() / 2f,
                    radius,
                    48
                );
            }
        }

        List<Building> buildings = buildingSystem.getBuildings();

        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // =====================================================
        // JUGADOR + ENEMIGO - SPRITES
        // =====================================================

        batch.setProjectionMatrix(
            camera.combined
        );

        batch.begin();

        buildingRenderer.update(delta);

        for (Building building : buildings) {
            buildingRenderer.render(building);
        }

        if (lluvia.isActive() && lluvia.getFrame() != null) {

            playerRenderer.setOverride(
                lluvia.getFrame(),
                lluvia.isFlipped(),
                lluvia.getHeightOffset()
            );

        } else {

            playerRenderer.clearOverride();
        }

        playerRenderer.render(
            player
        );

        for (Proyectil proyectil : combatSystem.getProyectiles()) {
            arrowRenderer.render(proyectil);
        }

        batch.end();

        // =====================================================
        // CONSTRUCCION: fantasma y resaltado de demolicion
        // =====================================================

        if (buildMenu.getMode() == BuildMenu.Mode.PLACING) {

            BuildingType ghostType = buildMenu.getSelectedType();
            Vector2 ghostMouse = getMouseWorld();

            float ghostX = ghostMouse.x - ghostType.getWidth() / 2f;
            float ghostY = ghostMouse.y - ghostType.getHeight() / 2f;

            buildMenu.renderGhost(
                shapeRenderer,
                camera,
                ghostType,
                ghostX,
                ghostY,
                buildMenu.getPlacementRotation(),
                buildingSystem.canPlace(
                    ghostType,
                    ghostX,
                    ghostY,
                    buildMenu.getPlacementRotation(),
                    player,
                    collisionManager,
                    MAP_WIDTH,
                    MAP_HEIGHT,
                    enemies
                )
            );

        } else if (buildMenu.getMode() == BuildMenu.Mode.DEMOLISH) {

            Vector2 demolishMouse = getMouseWorld();

            Building target = buildingSystem.getBuildingAt(
                demolishMouse.x,
                demolishMouse.y
            );

            if (target != null) {
                buildMenu.renderHighlight(shapeRenderer, camera, target);
            }
        }

        // =====================================================
        // CURSOR: mira mientras Laufey apunta (click derecho mantenido)
        // =====================================================

        cursorMira.setVisible(
            player.isAlive()
                &&
                !lluvia.isActive()
                &&
                player.getType() == CharacterType.LAUFEY
                &&
                gameInput.isAiming()
        );

        // =====================================================
        // HUD
        // =====================================================

        shapeRenderer.setProjectionMatrix(
            hudCamera.combined
        );

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        gameHUD.render(player, combatSystem, delta);

        gameHUD.renderStaminaBar(stamina.getRatio(), stamina.isExhausted());

        Troll boss = findBoss();

        if (boss != null && trollAIs.containsKey(boss) && trollAIs.get(boss).isEngaged()) {
            gameHUD.renderBossBar((float) boss.getHealth() / Troll.HEALTH);
        }

        if (player.getType() == CharacterType.LAUFEY) {
            gameHUD.renderSpecialBar(
                barraLaufey.getProgress(),
                barraLaufey.isFull()
            );
        }

        if (buildMenu.getMode() == BuildMenu.Mode.MENU) {
            Vector2 hudMouse = getMouseHud();
            buildMenu.renderPanelShapes(shapeRenderer, hudMouse.x, hudMouse.y);
        }

        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(hudCamera.combined);

        batch.begin();

        hudFont.setColor(Color.WHITE);
        hudFont.draw(batch, player.getType().getDisplayName(), 20, 504);

        if (player.getType() == CharacterType.LAUFEY && barraLaufey.isFull()) {
            hudFont.setColor(Color.GOLD);
            hudFont.draw(batch, "[Z] Lluvia de Flechas", 20, 487);
        }

        if (inBase && player.isAlive()) {
            hudFont.setColor(Color.GOLD);
            hudFont.draw(
                batch,
                "[TAB] Cambiar de personaje",
                20,
                470
            );
        }

        buildMenu.renderText(batch, hudFont, buildingSystem.hasShelter());

        if (boss != null && trollAIs.containsKey(boss) && trollAIs.get(boss).isEngaged()) {
            hudFont.setColor(Color.WHITE);
            hudFont.draw(batch, "TROLL", 200, 598);
        }

        batch.end();

        // =====================================================
        // GAME OVER
        // =====================================================

        if (!player.isAlive()) {

            deathTimer += delta;

            if (deathTimer >= DEATH_SCREEN_DELAY) {
                respawnAtBase();
            }
        }
    }

    @Override
    public void resize(
        int width,
        int height
    ) {

        viewport.update(
            width,
            height,
            true
        );

        hudCamera.setToOrtho(
            false,
            800,
            600
        );

        hudCamera.update();
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {

        batch.dispose();

        shapeRenderer.dispose();

        map.dispose();
        buildingRenderer.dispose();
        audioManager.dispose();
        resourceRenderer.dispose();
        arrowRenderer.dispose();
        cursorMira.dispose();
        hudFont.dispose();
        for (Enemy enemy : enemies) {
            if (enemy instanceof Pesadilla) {
                ((Pesadilla) enemy).dispose();
            } else if (enemy instanceof Draugr) {
                ((Draugr) enemy).dispose();
            } else if (enemy instanceof Aparicion) {
                ((Aparicion) enemy).dispose();
            } else if (enemy instanceof Troll) {
                ((Troll) enemy).dispose();
            }
        }
        spriteEnemyRenderer.dispose();
        pesadillaRenderer.dispose();
        pesadillas.clear();
        draugrAIs.clear();
        aparicionAIs.clear();
        trollAIs.clear();
    }
}
