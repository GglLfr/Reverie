package reverie.util.reflect;

public final class InstanceIntField<C> extends FieldHandle<C>{
    public InstanceIntField(Class<? super C> containing, String name){
        super(containing, name);
    }

    public native int get(C instance);

    public native void set(C instance, int value);
}
