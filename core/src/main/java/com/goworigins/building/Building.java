package com.goworigins.building;

import com.badlogic.gdx.math.Rectangle;

public class Building {

    private static final float EPSILON = 0.0001f;

    // (x, y) = esquina inferior izquierda SIN rotar; la rotacion gira alrededor del centro
    private final float x;
    private final float y;

    private final float width;
    private final float height;

    private final BuildingType type;

    // Grados, en sentido antihorario (0, 45, 90...)
    private final float rotation;

    // 4 esquinas del rectangulo ya rotado: x0, y0, x1, y1, ...
    private final float[] corners = new float[8];

    // Caja alineada a los ejes que contiene a la estructura rotada
    private final Rectangle bounds;

    // Solo los muros usan vida y temporizador de dano pasivo
    private int health;
    private float tickTimer = 0f;

    public Building(float x, float y, BuildingType type) {
        this(x, y, type, 0f);
    }

    public Building(float x, float y, BuildingType type, float rotation) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.rotation = rotation;

        this.width = type.getWidth();
        this.height = type.getHeight();
        this.health = type.getMaxHealth();

        float centerX = x + width / 2f;
        float centerY = y + height / 2f;

        double radians = Math.toRadians(rotation);
        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);

        float[] local = {
            -width / 2f, -height / 2f,
            width / 2f, -height / 2f,
            width / 2f, height / 2f,
            -width / 2f, height / 2f
        };

        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;

        for (int i = 0; i < 4; i++) {

            float lx = local[i * 2];
            float ly = local[i * 2 + 1];

            float cx = centerX + lx * cos - ly * sin;
            float cy = centerY + lx * sin + ly * cos;

            corners[i * 2] = cx;
            corners[i * 2 + 1] = cy;

            minX = Math.min(minX, cx);
            minY = Math.min(minY, cy);
            maxX = Math.max(maxX, cx);
            maxY = Math.max(maxY, cy);
        }

        bounds = new Rectangle(minX, minY, maxX - minX, maxY - minY);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getRotation() {
        return rotation;
    }

    public BuildingType getType() {
        return type;
    }

    // Caja que contiene a la estructura (aproximada si esta rotada)
    public Rectangle getBounds() {
        return bounds;
    }

    // Se mantiene por compatibilidad: usar overlaps() para colisiones exactas
    public Rectangle getHitbox() {
        return bounds;
    }

    // =========================================================
    // COLISIONES EXACTAS (rectangulo rotado)
    // =========================================================

    public boolean overlaps(Rectangle rectangle) {
        return polygonsOverlap(corners, rectangleCorners(rectangle));
    }

    public boolean overlaps(Building other) {
        return polygonsOverlap(corners, other.corners);
    }

    public boolean contains(float px, float py) {

        float centerX = x + width / 2f;
        float centerY = y + height / 2f;

        double radians = Math.toRadians(-rotation);
        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);

        float dx = px - centerX;
        float dy = py - centerY;

        float localX = dx * cos - dy * sin;
        float localY = dx * sin + dy * cos;

        return Math.abs(localX) <= width / 2f && Math.abs(localY) <= height / 2f;
    }

    private static float[] rectangleCorners(Rectangle r) {
        return new float[] {
            r.x, r.y,
            r.x + r.width, r.y,
            r.x + r.width, r.y + r.height,
            r.x, r.y + r.height
        };
    }

    // Teorema del eje separador (si solo se tocan los bordes, NO cuenta como choque)
    private static boolean polygonsOverlap(float[] a, float[] b) {
        return !hasSeparatingAxis(a, b) && !hasSeparatingAxis(b, a);
    }

    private static boolean hasSeparatingAxis(float[] a, float[] b) {

        int n = a.length / 2;

        for (int i = 0; i < n; i++) {

            int j = (i + 1) % n;

            float edgeX = a[j * 2] - a[i * 2];
            float edgeY = a[j * 2 + 1] - a[i * 2 + 1];

            float length = (float) Math.sqrt(edgeX * edgeX + edgeY * edgeY);

            if (length < EPSILON) {
                continue;
            }

            float normalX = -edgeY / length;
            float normalY = edgeX / length;

            float minA = Float.MAX_VALUE;
            float maxA = -Float.MAX_VALUE;
            float minB = Float.MAX_VALUE;
            float maxB = -Float.MAX_VALUE;

            for (int k = 0; k < a.length / 2; k++) {
                float p = a[k * 2] * normalX + a[k * 2 + 1] * normalY;
                minA = Math.min(minA, p);
                maxA = Math.max(maxA, p);
            }

            for (int k = 0; k < b.length / 2; k++) {
                float p = b[k * 2] * normalX + b[k * 2 + 1] * normalY;
                minB = Math.min(minB, p);
                maxB = Math.max(maxB, p);
            }

            if (maxA <= minB + EPSILON || maxB <= minA + EPSILON) {
                return true;
            }
        }

        return false;
    }

    // =========================================================
    // VIDA (muros)
    // =========================================================

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return type.getMaxHealth();
    }

    public void takeDamage(int damage) {
        health -= damage;

        if (health < 0) {
            health = 0;
        }
    }

    public boolean isDestroyed() {
        return type.getMaxHealth() > 0 && health <= 0;
    }

    public float getTickTimer() {
        return tickTimer;
    }

    public void setTickTimer(float tickTimer) {
        this.tickTimer = tickTimer;
    }
}
