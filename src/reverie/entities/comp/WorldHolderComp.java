package reverie.entities.comp;

import ent.anno.Annotations.*;
import mindustry.gen.*;
import reverie.gen.*;
import reverie.world.scope.*;

import static reverie.States.*;

@EntityComponent(base = true)
@EntityDef(WorldHolderc.class)
abstract class WorldHolderComp implements Syncc{
    WorldScopeRef ref;

    @Override
    public void add(){
        worlds().group.add(self());
    }

    @Override
    public void remove(){
        worlds().group.remove(self());
    }
}
