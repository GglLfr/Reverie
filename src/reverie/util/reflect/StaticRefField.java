package reverie.util.reflect;

public final class StaticRefField<C, T> extends FieldHandle<C>{
    public StaticRefField(Class<? super C> containing, String name){
        super(containing, name);
    }

    public native T get();

    public native void set(T value);
}
