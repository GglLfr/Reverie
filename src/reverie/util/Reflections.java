package reverie.util;

@SuppressWarnings("unchecked")
public final class Reflections{
    private Reflections(){
        throw new AssertionError();
    }

    public static <T> Class<T> findClass(String name){
        try{
            return (Class<T>)Class.forName(name, false, Reflections.class.getClassLoader());
        }catch(ClassNotFoundException | NoClassDefFoundError e){
            throw new RuntimeException(e);
        }
    }
}
