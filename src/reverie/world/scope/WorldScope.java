package reverie.world.scope;

import arc.*;
import arc.struct.*;
import arc.util.*;
import mindustry.game.EventType.*;
import reverie.world.scope.adapter.*;

public final class WorldScope implements Disposable{
    static final Seq<WorldScope> all = new Seq<>();
    static WorldScope topLevel, current;
    static boolean io;

    static{
        all.add(topLevel = current = new WorldScope());
        topLevel.initTopLevel();

        Events.on(ResetEvent.class, e -> { // TODO: Rebind event on top-level scope migration.
            if(topLevel != current) throw new AssertionError("Top-level scope must be the current one");

            WorldScope retain = null;
            for(var scope : all){
                if(scope == topLevel){
                    if(retain != null) throw new AssertionError("Multiple top-level world scope");
                    else retain = scope;
                }else scope.dispose();
            }

            if(retain == null) throw new AssertionError("No top-level world scope");
            all.clear();
            all.add(retain);
        });
    }

    // NOTE: Top-level scopes *never* have their `depth` set to 0, it must be at least 1.
    //       Analogously, it is as if the game is within the context of the top-level scope's `with()`.
    private int depth;
    private boolean disposed = true;
    private final Adapter<?>[] adapters = new Adapter[]{
        // NOTE: Never rearrange this, they are arranged by dependency order.
        new EventsAdapter(),
        new TimeAdapter(),
    };

    void initTopLevel(){
        for(var adapter : adapters) adapter.adaptCurrent();
        depth = 1;
        disposed = false;
    }

    void initDownstream(){
        disposed = true;
        int i = 0;
        try{
            for(; i < adapters.length; i++){
                adapters[i].createNew();
                adapters[i].begin();
            }
            disposed = false;
        }finally{
            for(i--; i >= 0; i--){
                if(disposed) adapters[i].endAndDispose();
                else adapters[i].end();
            }
        }
    }

    public static WorldScope fork(){
        if(io) throw new IllegalStateException("Do not call `fork()` while saving to/reading from saves");

        var out = new WorldScope();
        all.add(out);
        out.initDownstream();
        return out;
    }

    /** @return Whether this world scope is top-level <b>and</b> not currently within the context of another scope. */
    public boolean isRootNoncapturing(){
        return this == topLevel && this == current && depth == 1;
    }

    public <E extends Throwable> boolean with(int maxDepth, WorldCapture<E> run) throws E{
        maxDepth = Math.max(maxDepth, 1);

        if(disposed) throw new IllegalStateException("World scope is disposed or has not been initialized");
        if(depth >= maxDepth) return false;

        if(this == current){
            depth++;
            try{
                run.run();
                return true;
            }finally{
                depth--;
            }
        }

        var prev = current;
        current = this;
        depth++;

        for(var adapter : adapters) adapter.begin();
        try{
            run.run();
            return true;
        }finally{
            for(int i = adapters.length - 1; i >= 0; i--) adapters[i].end();
            depth--;
            current = prev;
        }
    }

    @Override
    public void dispose(){
        if(disposed) return;

        if(this == topLevel)
            throw new IllegalStateException("Cannot `dispose()` the top-level scope");
        if(depth != 0)
            throw new IllegalStateException("`dispose()` must only be called outside of `with()`");

        disposed = true;

        var prev = current;
        current = this;
        for(var adapter : adapters) adapter.begin();

        try{
            Throwable failure = null;
            for(int i = adapters.length - 1; i >= 0; i--){
                try{
                    adapters[i].endAndDispose();
                }catch(RuntimeException | Error e){
                    if(failure == null) failure = e;
                    else if(failure != e) failure.addSuppressed(e);
                }
            }

            if(failure instanceof RuntimeException e) throw e;
            if(failure instanceof Error e) throw e;
        }finally{
            current = prev;
        }
    }

    @Override
    public boolean isDisposed(){
        return disposed;
    }

    public interface WorldCapture<E extends Throwable>{
        void run() throws E;
    }
}