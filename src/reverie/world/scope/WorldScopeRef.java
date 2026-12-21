package reverie.world.scope;

import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import ent.anno.Annotations.*;

import java.lang.ref.*;

import static reverie.world.scope.WorldScope.*;

@TypeIOHandler
public final class WorldScopeRef{
    private static final Seq<WeakReference<WorldScopeRef>> refs = new Seq<>(false);

    private WorldScope scope;
    private int id;

    private WorldScopeRef(){
        refs.add(new WeakReference<>(this));
    }

    public WorldScopeRef(WorldScope scope){
        this();
        this.scope = scope;
        id = all.indexOf(scope); // TODO: Support removals.
    }

    static void clear(){
        refs.clear();
    }

    static void resolve(){
        var it = refs.iterator();
        while(it.hasNext()){
            var ref = it.next().get();
            if(ref == null){
                it.remove();
                continue;
            }

            ref.scope = all.get(ref.id);
        }
    }

    public WorldScope get(){
        if(scope == null) throw new IllegalStateException("Cannot `get()` before save-loading is completed");
        return scope;
    }

    // NOTE: Methods below are meant to only be used by entity serialization.
    public static void write(Writes writes, @Nullable WorldScopeRef ref){
        writes.i(ref == null ? -1 : ref.id);
    }

    public static @Nullable WorldScopeRef read(Reads reads){
        int id = reads.i();
        if(id == -1) return null;
        else{
            var out = new WorldScopeRef();
            out.id = id;
            return out;
        }
    }
}
