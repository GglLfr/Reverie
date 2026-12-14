package reverie.world.scope;

import arc.util.*;

/**
 * Responsible over scoped context binding to global modules. Implements {@link Disposable}, whose disposal methods are
 * called <b>within the context of the world scope</b>, so only dispose the currently bound modules instead of this
 * adapter's instance fields.
 * @see WorldScope
 */
public interface Adapter extends Disposable{
    void begin();

    void end();
}
