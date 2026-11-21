package com.goworigins.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.goworigins.animation.EnemyAnimator;
import com.goworigins.animation.FrameSet;
import com.goworigins.enemy.Enemy;

/**
 * Dibuja a TODOS los enemigos (Draugr, Pesadilla, Aparicion y Troll) usando su EnemyAnimator.
 * Si todavia no tienen sprites, dibuja un rectangulo de color.
 */
public class SpriteEnemyRenderer {

    private final SpriteBatch batch;
    private final Texture pixel;

    public SpriteEnemyRenderer(SpriteBatch batch) {

        this.batch = batch;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
    }

    public void render(Enemy enemy, EnemyAnimator animator, Color fallbackColor) {

        TextureRegion frame = animator.getFrame();
        FrameSet set = animator.getActiveSet();

        if (frame == null || set == null) {

            batch.setColor(enemy.isAlive() ? fallbackColor : Color.DARK_GRAY);

            batch.draw(
                pixel,
                enemy.getX(),
                enemy.getY(),
                enemy.getWidth(),
                enemy.getHeight()
            );

            batch.setColor(Color.WHITE);
            return;
        }

        float scale = set.getScale();

        float width = set.getDrawWidth() > 0 ? set.getDrawWidth() : frame.getRegionWidth() * scale;
        float height = set.getDrawHeight() > 0 ? set.getDrawHeight() : frame.getRegionHeight() * scale;

        TextureRegion drawFrame = new TextureRegion(frame);

        // Los sprites de los enemigos miran hacia la izquierda
        if (enemy.isFacingLeft()) {
            drawFrame.flip(true, false);
        }

        float drawY = set.isCenteredY()
            ? enemy.getY() + (enemy.getHeight() - height) / 2f + set.getYOffset()
            : enemy.getY() + set.getYOffset();

        batch.draw(
            drawFrame,
            enemy.getCenterX() - width / 2f,
            drawY,
            width,
            height
        );
    }

    public void dispose() {
        pixel.dispose();
    }
}
