package reverie.util.reflect;

import java.lang.invoke.*;
import java.lang.reflect.*;

public abstract sealed class RefField<C> permits StaticRefField{
    public final MethodHandle get, set;

    protected RefField(Class<C> containing, String name){
        try{
            var lookup = MethodHandles.lookup();
            var f = containing.getDeclaredField(name);
            f.setAccessible(true);

            get = lookup.unreflectGetter(f);
            if(!Modifier.isFinal(f.getModifiers())) set = lookup.unreflectSetter(f);
            else set = null;
        }catch(IllegalAccessException | NoSuchFieldException e){
            throw new RuntimeException(e);
        }
    }
}
