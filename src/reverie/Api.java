package reverie;

import static arc.Core.*;

public final class Api{
    public static final int level = app.isAndroid() ? app.getVersion() : Integer.MAX_VALUE;

    // Min SDK on Android is 26.
    // TODO: The above assumption currently makes the mod break on Android...
    //       ... but I really couldn't care less even if I tried. Just wait for v9 to come out.
    public static final int
        memoryOrder = 33;

    private Api(){
        throw new AssertionError();
    }
}
