package reverie.world.scope;

import arc.func.*;
import reverie.util.*;
import reverie.util.collection.*;

import java.util.*;

@SuppressWarnings("unchecked")
public final class WorldScoped{
    private static Cons<WorldScope>[] onScoped = new Cons[0];

    private WorldScoped(){
        throw new AssertionError();
    }

    public static void trigger(){
        Tasks.onMain(() -> {
            for(var cons : onScoped) cons.get(WorldScope.current);
        });
    }

    public static void scoped(Cons<WorldScope> cons){
        Tasks.onMain(() -> {
            var extended = Arrays.copyOf(onScoped, onScoped.length + 1);
            extended[onScoped.length] = cons;
            onScoped = extended;
        });
    }

    public static <T> void scoped(WeakRefMap<WorldScope, T> map, Prov<T> prov){
        scoped(state -> map.put(state, prov.get()));
    }
}
