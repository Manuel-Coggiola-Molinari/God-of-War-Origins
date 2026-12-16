package com.goworigins.player;

import com.goworigins.animation.PlayerAnimation;

import java.util.EnumMap;
import java.util.Map;

public class Player {

    public static final int MAX_HEALTH = 100;

    private float x;
    private float y;

    private float speed;
    private PlayerAnimation animation;

    // Cada personaje tiene su propia vida
    private final Map<CharacterType, Integer> healths =
        new EnumMap<>(CharacterType.class);

    private boolean damaged = false;

    private boolean invulnerable = false;

    private CharacterType type;

    public Player(float x, float y, float speed) {
        this(x, y, speed, CharacterType.KRATOS);
    }

    public Player(float x, float y, float speed, CharacterType type) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.type = type;

        for (CharacterType characterType : CharacterType.values()) {
            healths.put(characterType, MAX_HEALTH);
        }

        animation = new PlayerAnimation();
    }

    public CharacterType getType() {
        return type;
    }

    public void setType(CharacterType type) {
        this.type = type;
    }

    public void move(float deltaX, float deltaY) {
        x += deltaX;
        y += deltaY;

        animation.updateDirection(deltaX, deltaY);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getSpeed() {
        return speed;
    }

    public PlayerAnimation.Direction getDirection() {
        return animation.getDirection();
    }

    public float getDirectionX() {

        switch (animation.getDirection()) {
            case LEFT:
                return -1f;

            case RIGHT:
                return 1f;

            default:
                return 0f;
        }
    }

    public float getDirectionY() {

        switch (animation.getDirection()) {
            case DOWN:
                return -1f;

            case UP:
                return 1f;

            default:
                return 0f;
        }
    }

    public void update(float delta) {
        animation.update(delta);
    }

    // El dano se aplica al personaje activo
    public void takeDamage(int damage) {

        if (invulnerable || !isAlive()) {
            return;
        }

        int health = healths.get(type) - damage;

        if (health < 0) {
            health = 0;
        }

        healths.put(type, health);

        damaged = true;
    }

    public void setInvulnerable(boolean invulnerable) {
        this.invulnerable = invulnerable;
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public boolean consumeDamage() {

        if (damaged) {
            damaged = false;
            return true;
        }

        return false;
    }

    // Vida del personaje activo
    public int getHealth() {
        return healths.get(type);
    }

    public int getHealth(CharacterType characterType) {
        return healths.get(characterType);
    }

    // Revive al personaje activo con la vida completa (al volver a la base)
    public void revive() {
        healths.put(type, MAX_HEALTH);
        damaged = false;
    }

    // Cura al personaje activo (sin pasar del maximo)
    public void heal(int amount) {

        if (!isAlive()) {
            return;
        }

        healths.put(type, Math.min(MAX_HEALTH, healths.get(type) + amount));
    }

    public int getMaxHealth() {
        return MAX_HEALTH;
    }

    public boolean isAlive() {
        return getHealth() > 0;
    }
}
