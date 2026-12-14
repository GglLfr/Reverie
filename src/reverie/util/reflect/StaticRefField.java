package reverie.util.reflect;

public final class StaticRefField<C, T> extends RefField<C>{
    public StaticRefField(Class<C> containing, String name){
        super(containing, name);
    }
    
    public native T get();

    public native void set(T value);
}
