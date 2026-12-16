
package com.goworigins.resources;

public class ResourceNode {

    public enum ResourceType {

        // cantidad por defecto, recursos que da cada golpe
        ARBOL(10, 2),
        ROCA(8, 2),
        MINERAL(6, 1),   // antiguo: se dibuja como hierro
        HIERRO(6, 1),
        ORO(5, 1),
        AMATISTA(4, 1),
        ESMERALDA(4, 1),
        RUBI(4, 1),
        ZAFIRO(4, 1);

        private final int defaultAmount;
        private final int defaultPerGather;

        ResourceType(int defaultAmount, int defaultPerGather) {
            this.defaultAmount = defaultAmount;
            this.defaultPerGather = defaultPerGather;
        }

        public int getDefaultAmount() { return defaultAmount; }
        public int getDefaultPerGather() { return defaultPerGather; }

        // Por nombre, ignorando mayusculas y tildes ("Árbol" -> ARBOL); null si no existe
        public static ResourceType fromName(String name) {

            String key = com.goworigins.world.Zone.normalize(name).toUpperCase();

            for (ResourceType type : values()) {
                if (type.name().equals(key)) {
                    return type;
                }
            }

            return null;
        }
    }

    private final ResourceType type;
    private final float x;
    private final float y;
    private final float width;
    private final float height;
    private int resources;
    private final int initialResources;
    private final int resourcesPerGather;

    public ResourceNode(
        ResourceType type,
        float x,
        float y,
        float width,
        float height,
        int resources,
        int resourcesPerGather
    ) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.resources = resources;
        this.initialResources = resources;
        this.resourcesPerGather = resourcesPerGather;
    }

    public boolean recolectar() {
        if (resources <= 0) {
            return false;
        }

        resources -= Math.min(resources, resourcesPerGather);
        return true;
    }

    public boolean agotado() {
        return resources <= 0;
    }

    public ResourceType getType() {
        return type;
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

    public int getInitialResources() {
        return initialResources;
    }

    public int getResources() {
        return resources;
    }
}
