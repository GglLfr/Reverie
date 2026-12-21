package reverie.content;

import mindustry.world.*;
import reverie.world.blocks.dock.*;
import reverie.world.blocks.environment.*;

public final class RBlocks{
    public static Block
        expendableDock,
        worldLink;

    private RBlocks(){
        throw new AssertionError();
    }

    public static void load(){
        expendableDock = new CentralDock("expendable-dock"){{
            size = 3;
        }};

        worldLink = new WorldLinkLayer("world-link-layer");
    }
}
