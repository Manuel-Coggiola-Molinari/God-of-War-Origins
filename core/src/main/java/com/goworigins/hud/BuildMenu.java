package com.goworigins.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.goworigins.building.Building;
import com.goworigins.building.BuildingType;

/**
 * Menu de construccion (tecla B).
 *
 * Modos:
 *  - CLOSED:   cerrado
 *  - MENU:     panel con las estructuras (click o teclas 1-6)
 *  - PLACING:  la estructura elegida sigue al mouse como "fantasma"
 *  - DEMOLISH: click sobre una estructura para demolerla
 */
public class BuildMenu {

    public enum Mode { CLOSED, MENU, PLACING, DEMOLISH }

    private static final BuildingType[] TYPES = BuildingType.values();
    private static final int DEMOLISH_INDEX = TYPES.length;
    private static final int ENTRIES = TYPES.length + 1;

    // Diseno provisorio del panel (coordenadas del HUD, 800x600)
    private static final float PANEL_X = 560f;
    private static final float PANEL_Y = 330f;
    private static final float PANEL_WIDTH = 230f;
    private static final float PANEL_HEIGHT = 250f;
    private static final float FIRST_BASELINE = 535f;
    private static final float LINE_HEIGHT = 30f;

    private static final Color GHOST_VALID = new Color(0.2f, 1f, 0.2f, 0.45f);
    private static final Color GHOST_INVALID = new Color(1f, 0.2f, 0.2f, 0.45f);

    private Mode mode = Mode.CLOSED;
    private BuildingType selectedType = BuildingType.MURO;

    // Grados (0, 45, 90...), solo para estructuras rotables (el muro)
    private int rotation = 0;

    public boolean isActive() {
        return mode != Mode.CLOSED;
    }

    public Mode getMode() {
        return mode;
    }

    public BuildingType getSelectedType() {
        return selectedType;
    }

    // direction: +1 izquierda (antihorario), -1 derecha (horario)
    public void rotate(int direction) {

        if (mode == Mode.PLACING && selectedType.isRotatable()) {
            rotation = ((rotation + 45 * direction) % 360 + 360) % 360;
        }
    }

    // Rotacion con la que se coloca la estructura elegida
    public int getPlacementRotation() {
        return selectedType.isRotatable() ? rotation : 0;
    }

    public void close() {
        mode = Mode.CLOSED;
    }

    // Tecla B: cerrado -> menu, menu -> cerrado, colocando/demoliendo -> menu
    public void toggle() {

        if (mode == Mode.CLOSED || mode == Mode.PLACING || mode == Mode.DEMOLISH) {
            mode = Mode.MENU;
        } else {
            mode = Mode.CLOSED;
        }
    }

    // Teclas 1..6
    public void selectByNumber(int number) {

        if (!isActive() || number < 1 || number > ENTRIES) {
            return;
        }

        selectEntry(number - 1);
    }

    private void selectEntry(int index) {

        if (index == DEMOLISH_INDEX) {
            mode = Mode.DEMOLISH;
        } else {
            selectedType = TYPES[index];
            mode = Mode.PLACING;
        }
    }

    // Click sobre el panel (coordenadas del HUD)
    public void clickMenu(float hudX, float hudY) {

        if (mode != Mode.MENU) {
            return;
        }

        int index = indexAt(hudX, hudY);

        if (index >= 0) {
            selectEntry(index);
        }
    }

    private int indexAt(float hudX, float hudY) {

        if (hudX < PANEL_X || hudX > PANEL_X + PANEL_WIDTH) {
            return -1;
        }

        for (int i = 0; i < ENTRIES; i++) {

            float baseline = FIRST_BASELINE - i * LINE_HEIGHT;

            if (hudY >= baseline - 20 && hudY <= baseline + 8) {
                return i;
            }
        }

        return -1;
    }

    // =========================================================
    // DIBUJO EN EL MUNDO
    // =========================================================

    public void renderGhost(
        ShapeRenderer shapeRenderer,
        OrthographicCamera camera,
        BuildingType type,
        float x,
        float y,
        float rotation,
        boolean valid
    ) {

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(valid ? GHOST_VALID : GHOST_INVALID);
        shapeRenderer.rect(
            x, y,
            type.getWidth() / 2f, type.getHeight() / 2f,
            type.getWidth(), type.getHeight(),
            1f, 1f,
            rotation
        );
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(valid ? Color.GREEN : Color.RED);
        shapeRenderer.rect(
            x, y,
            type.getWidth() / 2f, type.getHeight() / 2f,
            type.getWidth(), type.getHeight(),
            1f, 1f,
            rotation
        );
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void renderHighlight(
        ShapeRenderer shapeRenderer,
        OrthographicCamera camera,
        Building building
    ) {

        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(
            building.getX(),
            building.getY(),
            building.getWidth() / 2f,
            building.getHeight() / 2f,
            building.getWidth(),
            building.getHeight(),
            1f,
            1f,
            building.getRotation()
        );
        shapeRenderer.end();
    }

    // =========================================================
    // DIBUJO EN EL HUD
    // =========================================================

    // Dentro de un shapeRenderer.begin(Filled) con la camara del HUD y blend activado
    public void renderPanelShapes(ShapeRenderer shapeRenderer, float hudX, float hudY) {

        if (mode != Mode.MENU) {
            return;
        }

        shapeRenderer.setColor(0f, 0f, 0f, 0.7f);
        shapeRenderer.rect(PANEL_X, PANEL_Y, PANEL_WIDTH, PANEL_HEIGHT);

        int hover = indexAt(hudX, hudY);

        for (int i = 0; i < ENTRIES; i++) {

            float baseline = FIRST_BASELINE - i * LINE_HEIGHT;

            if (i == hover) {
                shapeRenderer.setColor(1f, 1f, 1f, 0.18f);
                shapeRenderer.rect(PANEL_X + 4, baseline - 20, PANEL_WIDTH - 8, 28);
            }

            // Cuadradito con el color provisorio de la estructura
            if (i < TYPES.length) {
                shapeRenderer.setColor(TYPES[i].getColor());
                shapeRenderer.rect(PANEL_X + 38, baseline - 14, 14, 14);
            }
        }
    }

    public void renderText(
        SpriteBatch batch,
        BitmapFont font,
        boolean shelterBuilt
    ) {

        if (mode == Mode.MENU) {

            font.setColor(Color.GOLD);
            font.draw(batch, "CONSTRUCCION", PANEL_X + 12, PANEL_Y + PANEL_HEIGHT - 8);

            for (int i = 0; i < ENTRIES; i++) {

                float baseline = FIRST_BASELINE - i * LINE_HEIGHT;

                String label;

                if (i == DEMOLISH_INDEX) {
                    label = "Demoler";
                } else {
                    label = TYPES[i].getDisplayName();

                    if (TYPES[i] == BuildingType.REFUGIO && shelterBuilt) {
                        label += " (ya hay)";
                    }
                }

                font.setColor(Color.WHITE);
                font.draw(batch, (i + 1) + "", PANEL_X + 14, baseline);
                font.draw(batch, label, PANEL_X + 62, baseline);
            }

            font.setColor(Color.LIGHT_GRAY);
            font.draw(batch, "Click o teclas 1-6  |  B: cerrar", PANEL_X + 12, PANEL_Y + 20);

        } else if (mode == Mode.PLACING) {

            font.setColor(Color.GOLD);
            font.draw(
                batch,
                "Colocando: " + selectedType.getDisplayName()
                    + "  -  Click izq: colocar  -  Click der: cancelar  -  B: menu"
                    + (selectedType.isRotatable() ? "  -  Flechas izq/der: rotar" : ""),
                20,
                590
            );

        } else if (mode == Mode.DEMOLISH) {

            font.setColor(Color.GOLD);
            font.draw(
                batch,
                "Demoler: click izq sobre una estructura  -  Click der: cancelar  -  B: menu",
                20,
                590
            );
        }
    }
}
