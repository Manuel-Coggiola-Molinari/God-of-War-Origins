package com.goworigins.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.goworigins.audio.AudioManager;
import com.goworigins.player.CharacterType;

public class CharacterSelectScreen implements Screen {

    private final Game game;

    // null = se abrio desde el menu principal; si no, se abrio con TAB dentro de la partida
    private final GameScreen gameScreen;

    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont titleFont;
    private BitmapFont nameFont;
    private BitmapFont textFont;
    private GlyphLayout layout;
    private AudioManager audioManager;

    private OrthographicCamera camera;
    private Viewport viewport;

    private final CharacterType[] options = CharacterType.values();
    private int selectedIndex = 0;

    private static final float PANEL_WIDTH = 300f;
    private static final float PANEL_HEIGHT = 250f;
    private static final float PANEL_Y = 170f;
    private static final float[] PANEL_X = { 70f, 430f };

    private static final Color BG_BOTTOM = new Color(0.04f, 0.03f, 0.08f, 1f);
    private static final Color BG_TOP = new Color(0.12f, 0.10f, 0.20f, 1f);

    public CharacterSelectScreen(Game game) {
        this(game, null);
    }

    public CharacterSelectScreen(Game game, GameScreen gameScreen) {
        this.game = game;
        this.gameScreen = gameScreen;

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        camera = new OrthographicCamera();
        viewport = new FitViewport(800, 600, camera);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(2.6f);

        nameFont = new BitmapFont();
        nameFont.getData().setScale(2f);

        textFont = new BitmapFont();
        textFont.getData().setScale(1.2f);

        layout = new GlyphLayout();

        // Dentro de la partida sigue sonando la musica del juego
        if (gameScreen == null) {
            audioManager = new AudioManager("audio/music/menu.mp3");
        }

        if (gameScreen != null) {
            for (int i = 0; i < options.length; i++) {
                if (options[i] == gameScreen.getCurrentCharacter()) {
                    selectedIndex = i;
                }
            }
        }
    }

    @Override
    public void show() {
        camera.position.set(viewport.getWorldWidth() / 2f, viewport.getWorldHeight() / 2f, 0);
        camera.update();
    }

    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            selectedIndex = (selectedIndex - 1 + options.length) % options.length;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            selectedIndex = (selectedIndex + 1) % options.length;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {

            if (gameScreen != null) {
                game.setScreen(gameScreen);
            } else {
                game.setScreen(new MenuScreen(game));
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {

            if (gameScreen != null) {
                gameScreen.changeCharacter(options[selectedIndex]);
                game.setScreen(gameScreen);
            } else {
                game.setScreen(new GameScreen(game, options[selectedIndex]));
            }
            return;
        }

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        ScreenUtils.clear(0.02f, 0.02f, 0.03f, 1f);
        viewport.apply(true);

        // ---------- Fondo y paneles ----------
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.rect(
            0, 0,
            viewport.getWorldWidth(), viewport.getWorldHeight(),
            BG_BOTTOM, BG_BOTTOM, BG_TOP, BG_TOP
        );

        for (int i = 0; i < options.length; i++) {
            if (i == selectedIndex) {
                shapeRenderer.setColor(0.25f, 0.2f, 0.1f, 1f);
            } else {
                shapeRenderer.setColor(0.08f, 0.08f, 0.12f, 1f);
            }
            shapeRenderer.rect(PANEL_X[i], PANEL_Y, PANEL_WIDTH, PANEL_HEIGHT);
        }

        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.GOLD);
        shapeRenderer.rect(
            PANEL_X[selectedIndex] - 2,
            PANEL_Y - 2,
            PANEL_WIDTH + 4,
            PANEL_HEIGHT + 4
        );
        shapeRenderer.end();

        // ---------- Textos ----------
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        String title = "ELEGI TU PERSONAJE";
        layout.setText(titleFont, title);
        titleFont.draw(batch, title,
            (viewport.getWorldWidth() - layout.width) / 2f,
            520);

        for (int i = 0; i < options.length; i++) {

            CharacterType type = options[i];
            boolean selected = i == selectedIndex;

            nameFont.setColor(selected ? Color.GOLD : Color.LIGHT_GRAY);
            nameFont.draw(batch, type.getDisplayName(),
                PANEL_X[i], PANEL_Y + PANEL_HEIGHT - 30,
                PANEL_WIDTH, Align.center, false);

            textFont.setColor(selected ? Color.WHITE : Color.GRAY);
            textFont.draw(batch, type.getDescription(),
                PANEL_X[i] + 20, PANEL_Y + PANEL_HEIGHT - 100,
                PANEL_WIDTH - 40, Align.center, true);
        }

        String hint = "A / D para elegir  -  ENTER para jugar  -  ESC para volver";
        layout.setText(textFont, hint);
        textFont.setColor(Color.LIGHT_GRAY);
        textFont.draw(batch, hint,
            (viewport.getWorldWidth() - layout.width) / 2f,
            110);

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
        titleFont.dispose();
        nameFont.dispose();
        textFont.dispose();
        if (audioManager != null) {
            audioManager.dispose();
        }
    }
}
