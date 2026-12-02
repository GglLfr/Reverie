package reverie.content;

import mindustry.world.*;
import reverie.world.blocks.dock.*;

public final class RBlocks{
    public static Block expendableDock;

    private RBlocks(){
        throw new AssertionError();
    }

    public static void load(){
        expendableDock = new CentralDock("expendable-dock"){{
            size = 3;
        }};
    }
}
