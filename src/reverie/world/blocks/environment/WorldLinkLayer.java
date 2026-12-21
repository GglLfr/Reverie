package reverie.world.blocks.environment;

import arc.graphics.*;
import arc.graphics.g2d.*;
import mindustry.graphics.*;
import mindustry.world.blocks.environment.*;
import reverie.*;
import reverie.graphics.*;
import reverie.graphics.g2d.*;

import static mindustry.Vars.*;

public class WorldLinkLayer extends Floor{
    public WorldLinkLayer(String name){
        super(name);
        cacheLayer = CacheLayers.worldLink;
        variants = 0;
    }

    public static class WorldLinkCacheLayer extends CacheLayer{
        @Override
        public void begin(){
            renderer.effectBuffer.begin(Color.clear);
            renderer.blocks.floor.beginDraw();
        }

        @Override
        public void end(){
            renderer.effectBuffer.end();

            RShaders.worldLink.buffer = States.worlds().linkBuffer;
            Draw.blit(RShaders.worldLink);

            renderer.blocks.floor.beginDraw();
        }
    }
}
