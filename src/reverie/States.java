package reverie;

import arc.util.*;
import reverie.entities.*;
import reverie.util.collection.*;
import reverie.world.scope.*;

public final class States{
    private static final WeakRefMap<WorldScope, States> all = new WeakRefMap<>();

    public final WorldHolders worlds = new WorldHolders();

    static{
        Threads.daemon("Reverie-Cleaner", () -> {
            try{
                all.clean();
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
        });
    }

    public static void init(){
        WorldScope.scoped(all, States::new);
    }

    public static States get(){
        return all.get(WorldScope.current());
    }

    public static WorldHolders worlds(){
        return get().worlds;
    }
}
