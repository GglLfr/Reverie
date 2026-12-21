package reverie.world.scope;

import arc.*;
import arc.func.*;
import arc.struct.*;
import arc.util.*;
import mindustry.game.EventType.*;
import reverie.util.*;
import reverie.util.collection.*;
import reverie.world.scope.adapter.*;

import static mindustry.Vars.*;

public final class WorldScope implements Disposable{
    // TODO: Generational sparse set data structural to support O(1) addition and removal with stable IDs.
    static final Seq<WorldScope> all = new Seq<>();
    static WorldScope topLevel, current;
    static boolean io;

    static final Seq<Cons<WorldScope>> listeners = new Seq<>();

    // NOTE: Top-level scopes *never* have their `depth` set to 0, it must be at least 1.
    //       Analogously, it is as if the game is within the context of the top-level scope's `with()`.
    private int depth;
    private boolean disposed = true;
    private final Adapter<?>[] adapters = new Adapter[]{
        // NOTE: Never rearrange this, they are arranged by dependency order.
        new EventsAdapter(),
        new TimeAdapter(),
        new CoreAdapter(),
        new VarsAdapter(),
        new GroupsAdapter(),
        new SaveIOAdapter(),
    };

    void initTopLevel(){
        for(var adapter : adapters) adapter.adaptCurrent();
        depth = 1;
        disposed = false;
    }

    void initDownstream(){
        var prev = current;
        current = this;

        Throwable failure = null;
        disposed = true;
        int i = 0;

        try{
            for(; i < adapters.length; i++){
                adapters[i].createNew();
                adapters[i].begin();
            }

            for(var listener : listeners) listener.get(this);
            disposed = false;
        }catch(Throwable e){
            failure = e;
        }finally{
            if(failure != null) try{
                Events.fire(new WorldScopeDisposed());
            }catch(Throwable e){
                failure.addSuppressed(e);
            }

            for(i--; i >= 0; i--){
                if(failure != null){ // Implies `disposed == true`.
                    try{
                        adapters[i].endAndDispose();
                    }catch(Throwable e){
                        failure.addSuppressed(e);
                    }
                }else adapters[i].end();
            }

            current = prev;
            if(failure != null) Tasks.rethrowAsRuntime(failure);
        }
    }

    public static WorldScope current(){
        return current;
    }

    public static void scoped(Cons<WorldScope> cons){
        listeners.add(cons);
    }

    public static <T> void scoped(WeakRefMap<WorldScope, T> map, Prov<T> prov){
        listeners.add(s -> {
            map.put(s, prov.get());
            Events.on(WorldScopeDisposed.class, e -> map.remove(s));
        });
    }

    public static <E> void scoped(Class<E> eventType, Cons2<WorldScope, E> eventListener){
        listeners.add(s -> Events.on(eventType, listener -> eventListener.get(s, listener)));
    }

    public static void scoped(Object event, Cons<WorldScope> eventListener){
        listeners.add(s -> Events.run(event, () -> eventListener.get(s)));
    }

    /** Call <b>once</b> in the mod constructor in the main thread to initialize top-level world scope. */
    public static void init(){
        scoped(StateChangeEvent.class, (s, e) -> {
            if(!s.isRootNoncapturing()) return;
            for(var scope : all){
                if(scope == s) continue;
                if(!scope.with(1, () -> state.set(e.to))) throw new AssertionError("Unexpected recursion");
            }
        });

        scoped(ResetEvent.class, (s, e) -> {
            if(!s.isRootNoncapturing()) return;
            WorldScopeRef.clear();

            WorldScope retain = null;
            for(var scope : all){
                if(scope == s){
                    if(retain != null) throw new AssertionError("Multiple top-level world scope");
                    else retain = scope;
                }else scope.dispose();
            }

            if(retain == null) throw new AssertionError("No top-level world scope");
            all.clear();
            all.add(retain);

            System.gc(); // Try to dispose the inner worlds as soon as possible.
        });

        all.add(topLevel = current = new WorldScope());
        topLevel.initTopLevel();

        for(var listener : listeners) listener.get(topLevel);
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

        Throwable failure = null;
        try{
            Events.fire(new WorldScopeDisposed());
        }catch(Throwable e){
            failure = e;
        }

        try{
            for(int i = adapters.length - 1; i >= 0; i--){
                try{
                    adapters[i].endAndDispose();
                }catch(Throwable e){
                    if(failure == null) failure = e;
                    else failure.addSuppressed(e);
                }
            }

            if(failure != null) Tasks.rethrowAsRuntime(failure);
        }finally{
            current = prev;
        }
    }

    @Override
    public boolean isDisposed(){
        return disposed;
    }

    public static class WorldScopeDisposed{}

    public interface WorldCapture<E extends Throwable>{
        void run() throws E;
    }
}