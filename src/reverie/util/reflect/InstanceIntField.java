package reverie.util.reflect;

public final class InstanceIntField<C> extends FieldHandle<C>{
    public InstanceIntField(Class<?> containing, String name){
        super(containing, null, int.class, name);
    }

    public native int get(C instance);

    public native void set(C instance, int value);
}
