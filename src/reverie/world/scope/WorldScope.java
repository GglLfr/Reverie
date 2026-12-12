package reverie.world.scope;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import mindustry.*;
import mindustry.game.EventType.*;
import mindustry.game.*;
import reverie.graphics.gl.*;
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

    public static Object[] test(){
        var scope = new WorldScope();
        try{
            scope.capture(() -> {
                var oldRules = Vars.state.rules;
                var rules = new Rules();

                Vars.logic.reset();
                Vars.world.loadMap(Vars.maps.byName("Ancient Caldera"), rules);

                rules.retainContentFields(oldRules);
                Vars.state.rules = rules;
                Vars.state.rules.sector = null;
                Vars.state.rules.editor = false;
                Events.fire(new RulesLoadEvent(Vars.state.rules));
                Vars.logic.play();
                Events.fire(Trigger.newGame);
            });
        }catch(ScopeOverflowException e){
            throw new RuntimeException(e);
        }

        var fbo = new RFrameBuffer();
        Events.run(Trigger.update, () -> {
            try{
                scope.capture(() -> {
                    Vars.logic.update();

                    fbo.resize(Core.graphics.getWidth(), Core.graphics.getHeight());
                    fbo.begin(Color.clear);
                    Vars.renderer.update();
                    fbo.end();
                });
            }catch(ScopeOverflowException ignored){}
        });

        return new Object[]{scope, fbo};
    }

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
