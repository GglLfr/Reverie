package reverie.graphics.shaders;

import reverie.graphics.gl.*;

import static mindustry.Vars.*;
import static reverie.graphics.RShaders.*;

public class WorldLinkLayerShader extends RShader{
    public RFrameBuffer buffer;

    public WorldLinkLayerShader(){
        super(file("world-link-layer.vert"), file("world-link-layer.frag"));
    }

    @Override
    public void apply(){
        buffer.getTexture().bind(1);
        setUniformi("u_worldLink", 1);

        renderer.effectBuffer.getTexture().bind(0);
        setUniformi("u_texture", 0);
    }
}
