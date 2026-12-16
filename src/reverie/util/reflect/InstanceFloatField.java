package reverie.util.reflect;

public final class InstanceFloatField<C> extends FieldHandle<C>{
    public InstanceFloatField(Class<?> containing, String name){
        super(containing, null, float.class, name);
    }

    public native float get(C instance);

    public native void set(C instance, float value);
}
