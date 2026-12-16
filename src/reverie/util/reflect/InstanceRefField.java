package reverie.util.reflect;

import arc.util.*;

public final class InstanceRefField<C, T> extends FieldHandle<C>{
    public InstanceRefField(Class<?> containing, String name){
        super(containing, null, null, name);
    }

    public InstanceRefField(Class<?> containing, @Nullable Class<?> receiver, @Nullable Class<?> type, String name){
        super(containing, receiver, type, name);
    }

    public native T get(C instance);

    public native void set(C instance, T value);
}
