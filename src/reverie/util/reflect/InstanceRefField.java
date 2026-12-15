package reverie.util.reflect;

public final class InstanceRefField<C, T> extends FieldHandle<C>{
    public InstanceRefField(Class<? super C> containing, String name){
        super(containing, name);
    }

    public native T get(C instance);

    public native void set(C instance, T value);
}
