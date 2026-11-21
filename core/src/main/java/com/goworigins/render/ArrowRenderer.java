package com.goworigins.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.goworigins.combat.Proyectil;

public class ArrowRenderer {

    private final SpriteBatch batch;
    private final Texture texture;

    public ArrowRenderer(SpriteBatch batch) {

        this.batch = batch;

        // flecha.png: 44x8, apuntando hacia la derecha
        texture = new Texture("sprites/Characters/Laufey/atacar/flecha.png");
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    }

    public void render(Proyectil projectile) {

        float width = texture.getWidth();
        float height = texture.getHeight();

        float rotation = MathUtils.atan2(
            projectile.getDirY(),
            projectile.getDirX()
        ) * MathUtils.radiansToDegrees;

        batch.draw(
            texture,
            projectile.getX() - width / 2f,
            projectile.getY() - height / 2f,
            width / 2f,
            height / 2f,
            width,
            height,
            1f,
            1f,
            rotation,
            0,
            0,
            texture.getWidth(),
            texture.getHeight(),
            false,
            false
        );
    }

    public void dispose() {
        texture.dispose();
    }
}
