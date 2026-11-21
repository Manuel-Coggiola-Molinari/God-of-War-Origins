package com.goworigins.combat;

import com.badlogic.gdx.math.Rectangle;

public class Proyectil {

    private float x;
    private float y;

    private final float dirX;
    private final float dirY;

    private final float speed;
    private final float maxDistance;
    private final float size;
    private final int damage;

    private float traveled = 0f;
    private boolean active = true;

    public Proyectil(
        float x,
        float y,
        float dirX,
        float dirY,
        float speed,
        float maxDistance,
        float size,
        int damage
    ) {
        this.x = x;
        this.y = y;
        this.dirX = dirX;
        this.dirY = dirY;
        this.speed = speed;
        this.maxDistance = maxDistance;
        this.size = size;
        this.damage = damage;
    }

    public void update(float delta) {

        float step = speed * delta;

        x += dirX * step;
        y += dirY * step;
        traveled += step;

        if (traveled >= maxDistance) {
            active = false;
        }
    }

    public Rectangle getHitbox() {
        return new Rectangle(x - size / 2f, y - size / 2f, size, size);
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getDirX() { return dirX; }
    public float getDirY() { return dirY; }
    public int getDamage() { return damage; }
    public boolean isActive() { return active; }
    public void deactivate() { active = false; }
}
