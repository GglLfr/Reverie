package reverie.world.scope;

import arc.func.*;
import mindustry.core.*;
import reverie.util.*;
import reverie.util.collection.*;

import java.util.*;

import static mindustry.Vars.*;

@SuppressWarnings("unchecked")
public final class Scoped{
    private static Cons<GameState>[] onScoped = new Cons[0];

    private Scoped(){
        throw new AssertionError();
    }

    public static void trigger(){
        Tasks.onMain(() -> {
            for(var cons : onScoped) cons.get(state);
        });
    }

    public static void scoped(Cons<GameState> cons){
        Tasks.onMain(() -> {
            var extended = Arrays.copyOf(onScoped, onScoped.length + 1);
            extended[onScoped.length] = cons;
            onScoped = extended;
        });
    }

    public static <T> void scoped(WeakRefMap<GameState, T> map, Prov<T> prov){
        scoped(state -> map.put(state, prov.get()));
    }
}
