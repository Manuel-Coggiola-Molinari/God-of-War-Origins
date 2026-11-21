package com.goworigins.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.goworigins.building.Building;
import com.goworigins.building.BuildingType;

public class BuildingRenderer {

    // Fogata: 4 frames de 48x48 en una sola imagen
    private static final int CAMPFIRE_FRAME_SIZE = 48;
    private static final float CAMPFIRE_FRAME_DURATION = 0.12f;

    private SpriteBatch batch;

    private Texture refugeTexture;

    private Texture chestTexture;
    private Texture anvilTexture;

    private Texture campfireTexture;
    private TextureRegion[] campfireFrames;

    private Texture wallFullTexture;
    private Texture wallDamagedTexture;
    private Texture wallBrokenTexture;

    // Pixel blanco 1x1: sirve para dibujar los rectangulos provisorios
    private Texture pixel;

    private float stateTime = 0f;

    public BuildingRenderer(SpriteBatch batch) {

        this.batch = batch;

        refugeTexture = pixelArt("sprites/Builds/shelter.png");

        chestTexture = pixelArt("sprites/Builds/chest.png");
        anvilTexture = pixelArt("sprites/Builds/anvil.png");

        campfireTexture = pixelArt("sprites/Builds/campfire.png");
        campfireFrames = TextureRegion.split(
            campfireTexture,
            CAMPFIRE_FRAME_SIZE,
            CAMPFIRE_FRAME_SIZE
        )[0];

        wallFullTexture = pixelArt("sprites/Builds/Wall/wall_full.png");
        wallDamagedTexture = pixelArt("sprites/Builds/Wall/wall_damaged.png");
        wallBrokenTexture = pixelArt("sprites/Builds/Wall/wall_broken.png");

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
    }

    // Pixel art nitido (sin suavizado)
    private Texture pixelArt(String path) {

        Texture texture = new Texture(path);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        return texture;
    }

    // Avanza las animaciones (llama de la fogata)
    public void update(float delta) {
        stateTime += delta;
    }

    public void render(Building building) {

        float width = building.getWidth();
        float height = building.getHeight();

        switch (building.getType()) {

            case REFUGIO:
                batch.draw(
                    refugeTexture,
                    building.getX(),
                    building.getY(),
                    width,
                    height
                );
                return;

            case COFRE:
                batch.draw(chestTexture, building.getX(), building.getY(), width, height);
                return;

            case BANCO_MEJORA:
                batch.draw(anvilTexture, building.getX(), building.getY(), width, height);
                return;

            case FOGATA: {
                int index = (int) (stateTime / CAMPFIRE_FRAME_DURATION) % campfireFrames.length;

                batch.draw(
                    campfireFrames[index],
                    building.getX(),
                    building.getY(),
                    width,
                    height
                );
                return;
            }

            case MURO: {
                // El estado depende de la vida que le queda
                float ratio = (float) building.getHealth() / building.getMaxHealth();

                Texture texture;

                if (ratio > 2f / 3f) {
                    texture = wallFullTexture;
                } else if (ratio > 1f / 3f) {
                    texture = wallDamagedTexture;
                } else {
                    texture = wallBrokenTexture;
                }

                // El sprite se gira alrededor de su centro
                batch.draw(
                    texture,
                    building.getX(),
                    building.getY(),
                    width / 2f,
                    height / 2f,
                    width,
                    height,
                    1f,
                    1f,
                    building.getRotation(),
                    0,
                    0,
                    texture.getWidth(),
                    texture.getHeight(),
                    false,
                    false
                );
                return;
            }

            default:
                break;
        }

        // Rectangulo provisorio (cofre y banco, hasta tener sus sprites)
        batch.setColor(building.getType().getColor());

        batch.draw(
            pixel,
            building.getX(),
            building.getY(),
            width,
            height
        );

        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        refugeTexture.dispose();
        chestTexture.dispose();
        anvilTexture.dispose();
        campfireTexture.dispose();
        wallFullTexture.dispose();
        wallDamagedTexture.dispose();
        wallBrokenTexture.dispose();
        pixel.dispose();
    }
}
