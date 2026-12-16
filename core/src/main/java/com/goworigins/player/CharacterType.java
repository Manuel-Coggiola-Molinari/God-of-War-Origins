package com.goworigins.player;

public enum CharacterType {

    // nombre, carpeta de sprites, dano, cooldown (segundos), descripcion
    KRATOS(
        "Kratos",
        "Kratos",
        25,
        0.5f,
        "Combate cuerpo a cuerpo con el Hacha Leviatan. Mucho dano y poco alcance."
    ),

    LAUFEY(
        "Laufey",
        "Laufey",
        10,
        0.25f,
        "Combate a distancia con arco. Ataques rapidos con menos dano."
    );

    private final String displayName;
    private final String spriteFolder;
    private final int damage;
    private final float cooldown;
    private final String description;

    CharacterType(
        String displayName,
        String spriteFolder,
        int damage,
        float cooldown,
        String description
    ) {
        this.displayName = displayName;
        this.spriteFolder = spriteFolder;
        this.damage = damage;
        this.cooldown = cooldown;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getSpriteFolder() { return spriteFolder; }
    public int getDamage() { return damage; }
    public float getCooldown() { return cooldown; }
    public String getDescription() { return description; }

    public CharacterType next() {
        return this == KRATOS ? LAUFEY : KRATOS;
    }
}
