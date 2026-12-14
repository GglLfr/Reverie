package reverie.world.scope.adapters;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import reverie.util.*;
import reverie.world.scope.*;

import static mindustry.Vars.*;

public class CoreAdapter implements Adapter{
    private Camera camera;
    private Batch batch; // TODO: Duplicating SpriteBatches per world seems really excessive...
    // TODO: What to do with `Core.app`, `Core.settings`, etc.?
    // TODO: Sound/audio capturing as well.

    public CoreAdapter(boolean current){
        if(!headless){
            camera = current ? Core.camera : new Camera();
            batch = current ? Core.batch : Tasks.onMainWith(SpriteBatch::new);
        }
    }

    private void swap(){
        // @formatter:off
        var _camera = Core.camera; Core.camera = camera; camera = _camera;
        var _batch = Core.batch; Core.batch = batch; batch = _batch;
        // @formatter:on
    }

    @Override
    public void begin(){
        swap();
        if(!headless) Draw.reset();
    }

    @Override
    public void end(){
        swap();
    }

    @Override
    public void dispose(){
        Core.batch.dispose();
    }
}
