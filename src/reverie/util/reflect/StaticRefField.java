package reverie.util.reflect;

public final class StaticRefField<C, T> extends RefField<C>{
    public StaticRefField(Class<C> containing, String name){
        super(containing, name);
    }

    public T get(){
        throw new AssertionError("Compiler plugin should've inlined this");
    }

    public void set(T value){
        throw new AssertionError("Compiler plugin should've inlined this");
    }
}
