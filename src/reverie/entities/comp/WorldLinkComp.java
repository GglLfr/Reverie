package reverie.entities.comp;

import arc.math.geom.*;
import arc.util.*;
import ent.anno.Annotations.*;
import reverie.gen.*;
import reverie.graphics.gl.*;
import reverie.world.scope.*;
import reverie.world.scope.WorldScope.*;

import static mindustry.Vars.*;

@EntityComponent
@EntityDef(WorldLinkc.class)
abstract class WorldLinkComp implements WorldHolderc, Position{
    @Import WorldScopeRef ref;
    private transient @Nullable RFrameBuffer buffer;

    @SyncField(true) float x, y, z, xScl = 1f, yScl = 1f;
    @SyncField(false) float rotation;

    <E extends Throwable> void fork(WorldCapture<E> loader) throws E{
        // TODO: Support for world scope removals.
        if(ref != null) throw new IllegalStateException("Cannot `fork()` if the link is already attached");

        var s = state.getState();

        var scope = WorldScope.fork();
        ref = new WorldScopeRef(scope);
        if(!scope.with(1, () -> {
            loader.run();
            state.set(s); // TODO: `logic.play()` or something, also noting editor mode.
        })) throw new AssertionError("Unexpected recursion");
    }

    @Override
    public float getX(){
        return x;
    }

    @Override
    public float getY(){
        return y;
    }

    RFrameBuffer buffer(){
        if(headless) throw new UnsupportedOperationException("Cannot call `buffer()` on headless applications");
        if(buffer == null) buffer = new RFrameBuffer();
        return buffer;
    }

    @Override
    public void remove(){
        if(buffer != null){
            buffer.dispose();
            buffer = null;
        }
    }
}
