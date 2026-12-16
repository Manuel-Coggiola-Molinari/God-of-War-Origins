package com.goworigins.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.goworigins.animation.FrameSet;
import com.goworigins.world.Zone;

import java.util.List;

/**
 * Mapa completo (tecla M). Muestra la imagen del mapa, las zonas y donde esta el jugador.
 * Se cierra con M o ESC.
 */
public class MapScreen implements Screen {

    private static final String MAP_IMAGE = "DefinitveMap.png";

    private final Game game;
    private final Screen back;

    private final float mapWidth;
    private final float mapHeight;
    private final float playerX;
    private final float playerY;
    private final List<Zone> zones;
    private final float[] shelter;

    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();
    private final BitmapFont font = new BitmapFont();

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(800, 600, camera);

    private Texture mapTexture;

    // Rectangulo de pantalla donde se dibuja el mapa
    private final Rectangle view = new Rectangle(20, 70, 760, 480);

    public MapScreen(
        Game game,
        Screen back,
        float mapWidth,
        float mapHeight,
        float playerX,
        float playerY,
        List<Zone> zones,
        float[] shelter
    ) {
        this.game = game;
        this.back = back;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.playerX = playerX;
        this.playerY = playerY;
        this.zones = zones;
        this.shelter = shelter;

        String path = FrameSet.resolve(MAP_IMAGE);

        if (path != null) {
            mapTexture = new Texture(Gdx.files.internal(path));
            mapTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }

        // Respeta la proporcion del mapa dentro del recuadro
        float scale = Math.min(view.width / mapWidth, view.height / mapHeight);
        float width = mapWidth * scale;
        float height = mapHeight * scale;

        view.set(
            400 - width / 2f,
            310 - height / 2f,
            width,
            height
        );
    }

    @Override
    public void show() {
        camera.position.set(viewport.getWorldWidth() / 2f, viewport.getWorldHeight() / 2f, 0);
        camera.update();
    }

    private float toScreenX(float worldX) {
        return view.x + worldX / mapWidth * view.width;
    }

    private float toScreenY(float worldY) {
        return view.y + worldY / mapHeight * view.height;
    }

    @Override
    public void render(float delta) {

        if (
            Gdx.input.isKeyJustPressed(Input.Keys.M)
                || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
        ) {
            game.setScreen(back);
            return;
        }

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        ScreenUtils.clear(0.04f, 0.04f, 0.07f, 1f);
        viewport.apply(true);

        // ---------- imagen del mapa ----------
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if (mapTexture != null) {
            batch.draw(mapTexture, view.x, view.y, view.width, view.height);
        }

        batch.end();

        // ---------- fondo (si no hay imagen), zonas y jugador ----------
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        if (mapTexture == null) {
            shapeRenderer.setColor(0.15f, 0.25f, 0.15f, 1f);
            shapeRenderer.rect(view.x, view.y, view.width, view.height);
        }

        for (Zone zone : zones) {

            Rectangle area = zone.getArea();

            shapeRenderer.setColor(1f, 1f, 1f, 0.12f);
            shapeRenderer.rect(
                toScreenX(area.x),
                toScreenY(area.y),
                area.width / mapWidth * view.width,
                area.height / mapHeight * view.height
            );
        }

        // Refugio
        if (shelter != null) {
            shapeRenderer.setColor(Color.GOLD);
            shapeRenderer.rect(toScreenX(shelter[0]) - 4, toScreenY(shelter[1]) - 4, 8, 8);
        }

        // Jugador
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.circle(toScreenX(playerX + 25), toScreenY(playerY + 25), 6);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(toScreenX(playerX + 25), toScreenY(playerY + 25), 3);

        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(view.x, view.y, view.width, view.height);

        for (Zone zone : zones) {

            Rectangle area = zone.getArea();

            shapeRenderer.rect(
                toScreenX(area.x),
                toScreenY(area.y),
                area.width / mapWidth * view.width,
                area.height / mapHeight * view.height
            );
        }

        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // ---------- textos ----------
        batch.begin();

        font.setColor(Color.GOLD);
        font.draw(batch, "MAPA", 20, 585);

        font.setColor(Color.WHITE);
        font.draw(batch, "M / ESC para cerrar", 20, 50);

        for (Zone zone : zones) {

            font.setColor(Color.WHITE);
            font.draw(
                batch,
                zone.getName(),
                toScreenX(zone.getCenterX()) - 20,
                toScreenY(zone.getCenterY()) + 6
            );
        }

        font.setColor(Color.RED);
        font.draw(batch, "Vos", toScreenX(playerX + 25) + 8, toScreenY(playerY + 25) + 14);

        if (shelter != null) {
            font.setColor(Color.GOLD);
            font.draw(batch, "Refugio", toScreenX(shelter[0]) + 8, toScreenY(shelter[1]) + 4);
        }

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {

        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();

        if (mapTexture != null) {
            mapTexture.dispose();
            mapTexture = null;
        }
    }
}
