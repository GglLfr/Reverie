package reverie.util.reflect;

public final class InstanceFloatField<C> extends FieldHandle<C>{
    public InstanceFloatField(Class<? super C> containing, String name){
        super(containing, name);
    }

    public native float get(C instance);

    public native void set(C instance, float value);
}
