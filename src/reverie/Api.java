package reverie;

public final class Api{
    public static final int level;

    // Min SDK on Android is 26.
    // TODO: The above assumption currently makes the mod break on Android...
    //       ... but I really couldn't care less even if I tried. Just wait for v9 to come out.
    public static final int
        memoryOrder = 33;

    static{
        int sdk;
        try{
            var build = Class.forName("android.os.Build");
            var version = build.getField("VERSION").get(null);
            sdk = (int)version.getClass().getField("SDK_INT").get(version);
        }catch(ClassNotFoundException | NoSuchFieldException e){
            sdk = Integer.MAX_VALUE;
        }catch(IllegalAccessException e){
            throw new RuntimeException(e);
        }
        level = sdk;
    }

    private Api(){
        throw new AssertionError();
    }
}
