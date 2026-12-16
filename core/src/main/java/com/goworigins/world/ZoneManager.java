package com.goworigins.world;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

/**
 * Zonas del mapa, leidas de la capa de objetos "Zonas" de Tiled.
 * Cada zona es un rectangulo con nombre: Base, Bosque, Cuevas, Ruinas, Jefe...
 */
public class ZoneManager {

    public static final String LAYER_NAME = "Zonas";

    private final List<Zone> zones = new ArrayList<>();

    public ZoneManager(TiledMap map) {

        MapLayer layer = map.getLayers().get(LAYER_NAME);

        if (layer == null) {
            return;
        }

        for (MapObject object : layer.getObjects()) {

            if (!(object instanceof RectangleMapObject)) {
                continue;
            }

            String name = object.getName();

            if (name == null || name.trim().isEmpty()) {
                continue;
            }

            Rectangle rectangle = ((RectangleMapObject) object).getRectangle();

            zones.add(new Zone(name, new Rectangle(rectangle)));
        }
    }

    public boolean isEmpty() {
        return zones.isEmpty();
    }

    public List<Zone> getZones() {
        return zones;
    }

    public Zone getZoneAt(float x, float y) {

        for (Zone zone : zones) {
            if (zone.contains(x, y)) {
                return zone;
            }
        }

        return null;
    }

    // Todas las zonas con ese nombre (puede haber varias "Cuevas")
    public List<Zone> getByName(String name) {

        String key = Zone.normalize(name);
        List<Zone> result = new ArrayList<>();

        for (Zone zone : zones) {
            if (zone.getKey().equals(key)) {
                result.add(zone);
            }
        }

        return result;
    }
}
