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

import static mindustry.Vars.*;

public class Reverie extends Mod{
    protected static LoadedMod mod;

    public Reverie(){
        if(OS.isAndroid) throw new UnsupportedOperationException("Reverie is not supported yet on Android");

        Tasks.initMainThread();
        if(OS.hasEnvFlag("REVERIE_DEBUG")){
            Debugs.init();
        }

        Events.on(FileTreeInitEvent.class, e -> Tasks.onMain(() -> {
            mod = mods.getMod(Reverie.class);
            if(!isModEnabled()) return;

            RShaders.load();
            Draw2d.init();

            WorldScoped.trigger();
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
