package reverie.content;

import reverie.gen.*;

public final class RUnitTypes{
    private RUnitTypes(){
        throw new AssertionError();
    }

    public static void load(){
        EntityRegistry.registerUnits();
    }
}
