package reverie.util.reflect;

public final class StaticBooleanField<C> extends FieldHandle<C> implements Static{
    public StaticBooleanField(Class<?> containing, String name){
        super(containing, null, boolean.class, name);
    }

    public native boolean get();

    public native void set(boolean value);
}
