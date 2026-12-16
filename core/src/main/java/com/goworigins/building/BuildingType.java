package com.goworigins.building;

import com.badlogic.gdx.graphics.Color;

public enum BuildingType {

    // nombre, ancho, alto, color provisorio (r, g, b), bloquea al jugador, vida (0 = sin vida)
    REFUGIO("Refugio", 224, 192, 0.55f, 0.35f, 0.15f, true, 0),
    FOGATA("Fogata", 48, 48, 1.00f, 0.50f, 0.10f, true, 0),
    COFRE("Cofre", 40, 34, 0.80f, 0.65f, 0.20f, true, 0),
    BANCO_MEJORA("Banco de mejora", 48, 44, 0.35f, 0.45f, 0.70f, true, 0),
    MURO("Muro", 96, 40, 0.60f, 0.60f, 0.60f, false, 50);

    private final String displayName;
    private final float width;
    private final float height;
    private final Color color;
    private final boolean blocksPlayer;
    private final int maxHealth;

    BuildingType(
        String displayName,
        float width,
        float height,
        float r,
        float g,
        float b,
        boolean blocksPlayer,
        int maxHealth
    ) {
        this.displayName = displayName;
        this.width = width;
        this.height = height;
        this.color = new Color(r, g, b, 1f);
        this.blocksPlayer = blocksPlayer;
        this.maxHealth = maxHealth;
    }

    public String getDisplayName() { return displayName; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public Color getColor() { return color; }

    // false = intangible para los jugadores (el muro solo obstaculiza enemigos)
    public boolean blocksPlayer() { return blocksPlayer; }

    public int getMaxHealth() { return maxHealth; }

    // Solo el muro se puede rotar (de a 45 grados) al colocarlo
    public boolean isRotatable() { return this == MURO; }
}
