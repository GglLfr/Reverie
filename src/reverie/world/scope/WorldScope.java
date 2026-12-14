package reverie.world.scope;

import arc.*;
import arc.struct.*;
import arc.util.*;
import mindustry.game.EventType.*;
import mindustry.io.*;
import reverie.util.*;
import reverie.world.scope.adapters.*;

import java.io.*;

import static mindustry.Vars.*;

public class WorldScope implements Disposable{
    public static WorldScope topLevel, current;
    public static final IntMap<WorldScope> all; // TODO: Optimize into a sparse set-like data structure for O(1) access.
    private static final AdapterCtor[] adapterProviders;

    static{
        all = new IntMap<>();
        adapterProviders = new AdapterCtor[]{
            // NOTE: Never rearrange this. Some state creations strictly requires static global variables as well.
            //       Most common example is calling `Events.on()` on constructors.
            CoreAdapter::new,
            EventsAdapter::new,
            TimeAdapter::new,
            VarsAdapter::new,
            GroupsAdapter::new
        };

        topLevel = current = new WorldScope(0, true); // Initial top-level world from `Vars.init()`.
        all.put(0, topLevel);

        // TODO: This won't work once `topLevel` porting is done, as the event listeners aren't carried over.
        Events.on(ResetEvent.class, e -> {
            WorldScope retain = null;
            for(var scope : all.values()){
                if(scope == topLevel){
                    if(retain == null) retain = scope;
                    else throw new IllegalStateException("Multiple `topLevel` world scopes");
                }else{
                    scope.dispose();
                }
            }

            if(retain == null) throw new IllegalStateException("No `topLevel` world scope");
            all.clear();
            all.put(retain.id, retain);
        });
    }

    public final int id;
    private int depth;
    private final Adapter[] adapters = new Adapter[adapterProviders.length];

    private WorldScope(int id, boolean current){
        this.id = id;
        if(current){
            Iterables.map(adapters, adapterProviders, ctor -> ctor.get(false));
            depth = 1;
        }else{
            int i = 0;
            try{
                for(int len = adapterProviders.length; i < len; i++){
                    var adapter = adapterProviders[i].get(false);
                    adapter.begin();
                    adapters[i] = adapter;
                }

                WorldScoped.trigger();
            }finally{
                for(--i; i >= 0; i--) adapters[i].end();
            }
        }
    }

    public static WorldScope create(){
        WorldScope scope;
        all.put(all.size, scope = new WorldScope(all.size, false));
        return scope;
    }

    /** Must only be called within the top-level scope. Write the {@link #id} manually. */
    public static void write(WorldScope scope, OutputStream stream) throws IOException{
        try{
            scope.capture(1, () -> SaveIO.write(stream, new SaveOptions()));
        }catch(ScopeOverflowException e){
            throw new IOException("`WorldScope#write()` called outside the top-level scope.", e);
        }
    }

    /** Must only be called within the top-level scope. Read the {@link #id} and put inside {@link #all} manually. */
    public static WorldScope read(int id, InputStream stream) throws IOException{
        var scope = new WorldScope(id, false);
        try{
            scope.capture(1, () -> SaveIO.load(stream, world.context));
            return scope;
        }catch(ScopeOverflowException e){
            throw new IOException("`WorldScope#read()` called outside the top-level scope.", e);
        }
    }

    public void capture(int maxDepth, Runnable run) throws ScopeOverflowException{
        if(depth == maxDepth) throw new ScopeOverflowException();
        ++depth;

        var prev = current;
        int i = 0;

        try{
            current = this;
            for(int len = adapters.length; i < len; i++) adapters[i].begin();

            run.run();
        }finally{
            current = prev;
            --depth;
            for(--i; i >= 0; i--) adapters[i].end();
        }
    }

    @Override
    public void dispose(){
        try{
            capture(1, () -> {
                for(int i = adapters.length - 1; i >= 0; i--) adapters[i].dispose();
            });
        }catch(ScopeOverflowException ignored){}
        // TODO: *Really* shouldn't ignore this, but this edge case wouldn't happen in prod. Hopefully.
        //       This whole getup probably leaks memory anyway, thanks to Vanilla's lack of respect to `dispose()`.
    }

    public static class ScopeOverflowException extends Exception{}

    public interface AdapterCtor{
        Adapter get(boolean current);
    }
}
