package reverie.world.scope;

import arc.func.*;
import reverie.world.scope.adapters.*;

public class WorldScope{
    public static final int maxDepth = 16;
    private static final @SuppressWarnings("unchecked") Prov<Adapter>[] adapterProviders = new Prov[]{
        // NOTE: Never rearrange this. Some state creations strictly requires static global variables as well.
        //       Most common example is calling `Events.on()` on constructors.
        () -> new CoreAdapter(),
        () -> new EventsAdapter(),
        () -> new TimeAdapter(),
        () -> new GroupsAdapter(),
        () -> new VarsAdapter(),
    };

    private int depth = 0;
    private final Adapter[] adapters = new Adapter[adapterProviders.length];

    public WorldScope(){
        int i = 0;
        try{
            for(int len = adapterProviders.length; i < len; i++){
                var adapter = adapterProviders[i].get();
                adapter.begin();
                adapters[i] = adapter;
            }
        }finally{
            for(--i; i >= 0; i--) adapters[i].end();
        }
    }

    public void capture(Runnable run) throws ScopeOverflowException{
        capture(() -> {
            run.run();
            return null;
        });
    }

    public <T> T capture(Prov<T> run) throws ScopeOverflowException{
        if(depth == maxDepth) throw new ScopeOverflowException();

        ++depth;
        for(int i = 0, len = adapters.length; i < len; i++) adapters[i].begin();

        try{
            return run.get();
        }finally{
            --depth;
            for(int i = adapters.length - 1; i >= 0; i--) adapters[i].end();
        }
    }

    public static class ScopeOverflowException extends Exception{}
}
