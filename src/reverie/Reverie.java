package reverie;

import arc.*;
import arc.util.*;
import mindustry.game.EventType.*;
import mindustry.io.*;
import mindustry.mod.*;
import mindustry.mod.Mods.*;
import reverie.content.*;
import reverie.gen.*;
import reverie.graphics.*;
import reverie.graphics.g2d.*;
import reverie.io.*;
import reverie.util.*;
import reverie.util.debug.*;
import reverie.world.scope.*;

import static arc.Core.*;
import static mindustry.Vars.*;

public class Reverie extends Mod{
    private static LoadedMod mod;

    public Reverie(){
        if(!app.isDesktop()) throw new UnsupportedOperationException("Reverie is not supported yet on Android");

        Tasks.initMainThread();
        if(OS.hasEnvFlag("REVERIE_DEBUG")){
            Debugs.init();
        }

        Events.on(FileTreeInitEvent.class, e -> Tasks.onMain(() -> {
            mod = mods.getMod(Reverie.class);
            if(!isModEnabled()) return;

            if(!headless){
                CacheLayers.load();
                RShaders.load();
                Draw2d.init();
            }

            States.init();
            WorldScope.init();

            SaveVersion.addCustomChunk("reverie", new Chunks());
        }));
    }

    @Override
    public void loadContent(){
        EntityRegistry.register();

        RUnitTypes.load();
        RBlocks.load();
        RPlanets.load();
    }

    public static boolean isModEnabled(){
        return mod.enabled();
    }
}
