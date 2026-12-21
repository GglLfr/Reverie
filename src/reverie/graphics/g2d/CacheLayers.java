package reverie.graphics.g2d;

import mindustry.graphics.*;
import reverie.world.blocks.environment.WorldLinkLayer.*;

public final class CacheLayers{
    public static CacheLayer worldLink;

    private CacheLayers(){
        throw new AssertionError();
    }

    public static void load(){
        CacheLayer.add(worldLink = new WorldLinkCacheLayer());
    }
}
