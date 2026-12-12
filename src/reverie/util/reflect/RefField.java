package reverie.util.reflect;

import java.lang.invoke.*;
import java.lang.reflect.*;

public class RefField<C, T>{
    private final MethodHandle get, set;

    public RefField(Class<C> containingClass, Class<T> fieldClass, String fieldName){
        try{
            var field = containingClass.getDeclaredField(fieldName);
            field.setAccessible(true);
            if(field.getType() != fieldClass) throw new IllegalArgumentException("Mismatched field type");

            var lookup = MethodHandles.lookup();
            var get = lookup.unreflectGetter(field);

            int mods = field.getModifiers();
            boolean isStatic = Modifier.isStatic(mods), isFinal = Modifier.isFinal(mods);

            if(isStatic) get = MethodHandles.dropArguments(get, 0, Object.class);
            this.get = get.asType(MethodType.methodType(Object.class, Object.class));

            if(!isFinal){
                var set = lookup.unreflectSetter(field);
                if(isStatic) set = MethodHandles.dropArguments(set, 0, Object.class);
                this.set = set.asType(MethodType.methodType(void.class, Object.class, Object.class));
            }else{
                this.set = null;
            }
        }catch(NoSuchFieldException e){
            throw new RuntimeException("No such field `" + fieldName + "` in class `" + containingClass + "`");
        }catch(IllegalAccessException e){
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public T get(C instance){
        try{
            return (T)get.invokeExact(instance);
        }catch(RuntimeException | Error e){
            throw e;
        }catch(Throwable e){
            throw new RuntimeException(e);
        }
    }

    public void set(C instance, T newValue){
        if(set == null) throw new UnsupportedOperationException("Field is final");
        try{
            set.invokeExact(instance, newValue);
        }catch(RuntimeException | Error e){
            throw e;
        }catch(Throwable e){
            throw new RuntimeException(e);
        }
    }
}
