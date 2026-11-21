package com.goworigins.resources;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

/**
 * Crea los recursos (arboles, rocas, minerales) desde la capa de objetos "Recursos" de Tiled.
 *
 * Cada objeto es un rectangulo cuyo NOMBRE es el tipo: Arbol, Roca, Hierro, Oro,
 * Amatista, Esmeralda, Rubi o Zafiro. Propiedades opcionales (enteras):
 *   cantidad  -> cuantos recursos tiene
 *   porGolpe  -> cuantos da cada golpe
 */
public class ResourceLoader {

    public static final String LAYER_NAME = "Recursos";

    // Devuelve cuantos recursos se cargaron (0 si no hay capa)
    public static int load(TiledMap map, ResourceManager resourceManager) {

        MapLayer layer = map.getLayers().get(LAYER_NAME);

        if (layer == null) {
            return 0;
        }

        int count = 0;

        for (MapObject object : layer.getObjects()) {

            if (!(object instanceof RectangleMapObject)) {
                continue;
            }

            ResourceNode.ResourceType type = ResourceNode.ResourceType.fromName(object.getName());

            if (type == null) {
                System.out.println("Recurso desconocido en el mapa: " + object.getName());
                continue;
            }

            Rectangle rectangle = ((RectangleMapObject) object).getRectangle();

            int amount = object.getProperties().get("cantidad", type.getDefaultAmount(), Integer.class);
            int perGather = object.getProperties().get("porGolpe", type.getDefaultPerGather(), Integer.class);

            resourceManager.agregarNodo(new ResourceNode(
                type,
                rectangle.x,
                rectangle.y,
                rectangle.width,
                rectangle.height,
                amount,
                perGather
            ));

            count++;
        }

        return count;
    }
}
