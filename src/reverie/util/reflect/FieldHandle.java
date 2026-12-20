package reverie.util.reflect;

import arc.util.*;

import java.lang.invoke.*;
import java.lang.reflect.*;

public abstract sealed class FieldHandle<C> permits
    StaticRefField, StaticBooleanField,
    InstanceIntField, InstanceFloatField, InstanceRefField{
    public final MethodHandle get, set;

    protected FieldHandle(Class<?> containing, @Nullable Class<?> receiver, @Nullable Class<?> type, String name){
        if(receiver == null) receiver = containing;
        try{
            var lookup = MethodHandles.lookup();
            var f = containing.getDeclaredField(name);
            f.setAccessible(true);

            if(type == null) type = f.getType();

            boolean isStatic = this instanceof Static;
            if(Modifier.isStatic(f.getModifiers()) != isStatic)
                throw new NoSuchFieldException("Instance field reflected with static or vice versa (`" + name + "`)");

            var get = lookup.unreflectGetter(f);
            boolean adapt = !isStatic && containing != receiver || f.getType() != type;
            if(adapt) get = get.asType(MethodType.methodType(
                type,
                isStatic ? new Class<?>[0] : new Class<?>[]{receiver}
            ));
            this.get = get;

            if(!Modifier.isFinal(f.getModifiers())){
                var set = lookup.unreflectSetter(f);
                if(adapt) set = set.asType(MethodType.methodType(
                    void.class,
                    isStatic ? new Class<?>[]{type} : new Class<?>[]{receiver, type}
                ));
                this.set = set;
            }else set = null;
        }catch(IllegalAccessException | NoSuchFieldException e){
            throw new RuntimeException(e);
        }
    }
}
