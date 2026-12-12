package reverie;

import arc.*;
import arc.util.*;
import mindustry.game.EventType.*;
import mindustry.mod.*;
import mindustry.mod.Mods.*;
import reverie.content.*;
import reverie.gen.*;
import reverie.graphics.*;
import reverie.graphics.g2d.*;
import reverie.util.*;
import reverie.util.debug.*;

import static arc.Core.*;
import static mindustry.Vars.*;

public class Reverie extends Mod{
    public static final String logTag = "[Reverie]";

    protected static LoadedMod mod;

    public Reverie(){
        Tasks.initMainThread();
        if(OS.hasEnvFlag("REVERIE_DEBUG")){
            Debugs.init();
        }

        Events.on(FileTreeInitEvent.class, e -> app.post(() -> {
            mod = mods.getMod(Reverie.class);
            if(isModEnabled()){
                RShaders.load();
                Draw2d.init();
            }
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
