package reverie.graphics.shaders;

import arc.graphics.*;
import arc.math.geom.*;
import reverie.graphics.gl.*;
import reverie.world.blocks.dock.*;

import static arc.Core.*;
import static mindustry.Vars.*;
import static reverie.graphics.RShaders.*;

public class CentralDockLandShader extends RShader{
    private static final Vec2 v1 = new Vec2();

    public CentralDock dock;
    public Texture scene;
    public float time;

    public CentralDockLandShader(){
        super(file("central-dock.vert"), file("central-dock.frag"));
    }

    @Override
    public void apply(){
        scene.bind(0);
        setUniformi("u_scene", 0);
        setUniformf("u_camSize", camera.width, camera.height);
        setUniformf("u_furthest", v1.set(graphics.getWidth(), graphics.getHeight()).scl(0.5f / renderer.getDisplayScale()).len());
        setUniformf("u_time", time);
        setUniformf("u_tile", dock.tileDiagonal);
    }
}
