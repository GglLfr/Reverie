package reverie.util.reflect;

public final class StaticRefField<C, T> extends FieldHandle<C> implements Static{
    public StaticRefField(Class<?> containing, String name){
        super(containing, null, null, name);
    }

    public StaticRefField(Class<?> containing, Class<?> type, String name){
        super(containing, null, type, name);
    }

    public native T get();

    public native void set(T value);
}
