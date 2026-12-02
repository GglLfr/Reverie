package reverie.graphics.shaders;

import arc.graphics.*;
import reverie.graphics.gl.*;
import reverie.world.blocks.dock.*;

import static arc.Core.*;
import static reverie.graphics.RShaders.*;

public class CentralDockLandShader extends RShader{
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
        setUniformf("u_times", time, dock.tileUncoverTimeFrom, dock.tileUncoverTileTo, dock.tileUncoverPersist);

        setUniformf("u_tile", dock.tileDiagonal, 0f, 0f, 0f);
    }
}
