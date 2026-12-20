package reverie.entities;

import arc.*;
import mindustry.entities.*;
import mindustry.game.EventType.*;
import reverie.gen.*;

public class WorldHolders{
    public final EntityGroup<WorldHolder> group = new EntityGroup<>(WorldHolder.class, false, false);

    public WorldHolders(){
        Events.on(ResetEvent.class, e -> group.clear());
    }
}
