package com.goworigins.world;

import com.badlogic.gdx.math.Rectangle;

import java.text.Normalizer;

public class Zone {

    private final String name;
    private final String key;
    private final Rectangle area;

    public Zone(String name, Rectangle area) {
        this.name = name;
        this.key = normalize(name);
        this.area = area;
    }

    // Minusculas y sin tildes: "Cuevas" == "cuevas" == "CUEVAS"
    public static String normalize(String text) {

        if (text == null) {
            return "";
        }

        return Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase();
    }

    public String getName() { return name; }
    public String getKey() { return key; }
    public Rectangle getArea() { return area; }

    public boolean contains(float x, float y) {
        return area.contains(x, y);
    }

    public float getCenterX() {
        return area.x + area.width / 2f;
    }

    public float getCenterY() {
        return area.y + area.height / 2f;
    }
}
