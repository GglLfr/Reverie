package reverie.util.reflect;

import java.lang.invoke.*;
import java.lang.reflect.*;

public abstract sealed class FieldHandle<C> permits
    StaticRefField,
    InstanceIntField, InstanceFloatField, InstanceRefField{
    public final MethodHandle get, set;

    protected FieldHandle(Class<? super C> containing, String name){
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
