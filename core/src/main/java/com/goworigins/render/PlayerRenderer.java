package com.goworigins.render;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.goworigins.player.CharacterType;
import com.goworigins.player.Player;
import com.goworigins.animation.AnimationManager;
import com.goworigins.animation.PlayerAnimations;
import com.goworigins.animation.AnimationState;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class PlayerRenderer {

    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private AnimationManager animationManager;
    private PlayerAnimations animations;

    private boolean facingLeft = false;

    // Frame que reemplaza a la animacion normal (ataque especial)
    private TextureRegion overrideFrame = null;
    private boolean overrideFlipped = false;
    private float overrideYOffset = 0f;

    public PlayerRenderer(
        ShapeRenderer shapeRenderer,
        SpriteBatch batch
    ) {
        this.shapeRenderer = shapeRenderer;
        this.batch = batch;
    }

    public void render(Player player) {

        TextureRegion frame;
        boolean flip = facingLeft;
        float yOffset = 0f;

        if (overrideFrame != null) {
            frame = overrideFrame;
            flip = facingLeft ^ overrideFlipped;
            yOffset = overrideYOffset;
        } else {
            frame = getCurrentFrame();
        }

        if (frame != null) {

            float width;
            float height;

            if (player.getType() == CharacterType.KRATOS) {

                // Kratos: se mantiene el tamano fijo de siempre
                width = 100;
                height = 100;

                if (animations.getCurrentState() == AnimationState.DEATH) {
                    width = 120;
                    height = 120;
                }

            } else {

                // Laufey: cada frame se dibuja a su tamano real
                width = frame.getRegionWidth();
                height = frame.getRegionHeight();
            }

            TextureRegion drawFrame =
                new TextureRegion(frame);

            if (flip) {
                drawFrame.flip(true, false);
            }

            float drawX =
                player.getX() + 25f - width / 2f;

            float drawY = player.getY() + yOffset;

            batch.draw(
                drawFrame,
                drawX,
                drawY,
                width,
                height
            );

        } else {

            /*
             * Si todavía no existe una animación,
             * mostramos el cuadrado de prueba.
             */
            shapeRenderer.rect(
                player.getX(),
                player.getY(),
                50,
                50
            );
        }
    }

    public void setOverride(TextureRegion frame, boolean flipped, float yOffset) {
        overrideFrame = frame;
        overrideFlipped = flipped;
        overrideYOffset = yOffset;
    }

    public void clearOverride() {
        overrideFrame = null;
        overrideFlipped = false;
        overrideYOffset = 0f;
    }

    public void setAnimation(
        AnimationManager animationManager
    ) {
        this.animationManager = animationManager;
    }

    public void update(float delta) {

        if (animations != null) {
            animations.update(delta);
        }
    }

    public void setAnimations(
        PlayerAnimations animations
    ) {
        this.animations = animations;
    }

    public void setFacing(float directionX) {

        if (directionX < 0) {
            facingLeft = true;
        }

        if (directionX > 0) {
            facingLeft = false;
        }
    }

    public TextureRegion getCurrentFrame() {

        if (
            animations == null ||
                animations.getCurrentAnimation() == null
        ) {
            return null;
        }

        return animations
            .getCurrentAnimation()
            .getCurrentFrame();
    }
}
