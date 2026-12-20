package reverie.world.scope.adapter;

import arc.graphics.*;
import arc.util.*;
import reverie.world.scope.adapter.CoreAdapter.*;

import static arc.Core.*;
import static mindustry.Vars.*;

public final class CoreAdapter extends Adapter<CoreModule>{
    @Override
    protected CoreModule current(CoreModule dst){
        if(dst == null) dst = new CoreModule();
        if(!headless) dst.camera = camera;
        return dst;
    }

    @Override
    protected void apply(CoreModule src){
        if(!headless) camera = src.camera;
        src.clear();
    }

    @Override
    protected CoreModule create(){
        var out = new CoreModule();
        if(!headless) out.camera = new Camera();
        return out;
    }

    public static final class CoreModule implements Disposable{
        private Camera camera;

        @Override
        public void dispose(){
            clear();
        }

        private void clear(){
            camera = null;
        }
    }
}
