package com.goworigins.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.goworigins.enemy.PesadillaProjectile;

/**
 * Dibuja las bolas de energia de la Pesadilla (el cuerpo lo dibuja SpriteEnemyRenderer).
 * Los sprites se cargan una sola vez y los comparten todas las Pesadillas.
 */
public class PesadillaRenderer {

    private static final String BASE = "sprites/Enemies/Pesadilla/";
    private static final float SCALE = 1f / 3f;

    private final SpriteBatch batch;

    private final Texture projectileTexture;
    private final Texture impactTexture;

    private final TextureRegion projectileFrame;
    private final Animation<TextureRegion> impactAnimation;

    public PesadillaRenderer(SpriteBatch batch) {

        this.batch = batch;

        projectileTexture = new Texture(Gdx.files.internal(BASE + "bolaEnergia.png"));
        impactTexture = new Texture(Gdx.files.internal(BASE + "impacto.png"));

        // La bola de energia tiene un unico fotograma
        projectileFrame = TextureRegion.split(projectileTexture, 62, 40)[0][0];

        impactAnimation = new Animation<>(
            0.10f,
            TextureRegion.split(impactTexture, 59, 64)[0]
        );

        impactAnimation.setPlayMode(Animation.PlayMode.NORMAL);
    }

    public void renderProjectile(PesadillaProjectile projectile) {

        TextureRegion frame;

        if (projectile.isMoving()) {

            frame = projectileFrame;

        } else if (projectile.isImpacting()) {

            frame = impactAnimation.getKeyFrame(projectile.getImpactTime(), false);

        } else {
            return;
        }

        float width = frame.getRegionWidth() * SCALE;
        float height = frame.getRegionHeight() * SCALE;

        float centerX = projectile.getX() + projectile.getSize() / 2f;
        float centerY = projectile.getY() + projectile.getSize() / 2f;

        batch.draw(
            frame,
            centerX - width / 2f,
            centerY - height / 2f,
            width,
            height
        );
    }

    public void dispose() {
        projectileTexture.dispose();
        impactTexture.dispose();
    }
}
