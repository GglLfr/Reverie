package reverie.util;

import arc.func.*;

import java.lang.reflect.*;
import java.util.*;

public final class Iterables{
    private Iterables(){
        throw new AssertionError();
    }

    @SuppressWarnings("unchecked")
    public static <T> T[] newArray(Class<? super T> type, int length){
        return (T[])(type == Object.class ? new Object[length] : Array.newInstance(type, length));
    }

    public static <S, T> T[] map(T[] dst, S[] src, Func<S, T> mapper){
        if(dst.length < src.length) dst = Arrays.copyOf(dst, src.length);
        for(int i = 0, len = src.length; i < len; i++) dst[i] = mapper.get(src[i]);
        return dst;
    }

    public static <S, T> T[] parallelMap(T[] dst, S[] src, int batch, Func<S, T> mapper){
        if(dst.length < src.length) dst = Arrays.copyOf(dst, src.length);

        T[] finalDst = dst;
        Tasks.scope(scope -> split(src, 0, src.length, Math.max(batch, 1), (start, end) -> scope.get(() -> {
            for(int i = start; i < end; i++){
                finalDst[i] = mapper.get(src[i]);
            }
        })));

        return finalDst;
    }

    public static <T> int foldi(T[] collection, int init, IntFold<T> folder){
        for(var t : collection) init = folder.fold(init, t);
        return init;
    }

    public static <T> int foldi(Iterable<T> collection, int init, IntFold<T> folder){
        for(var t : collection) init = folder.fold(init, t);
        return init;
    }

    public static <T> void split(T[] array, int batch, Intc2 split){
        split(array, 0, array.length, batch, split);
    }

    public static <T> void split(T[] array, int start, int length, int batch, Intc2 split){
        int end = start + length;
        for(int i = start; i < end; i += batch){
            split.get(i, Math.min(i + batch, end));
        }
    }

    public interface IntFold<T>{
        int fold(int accum, T item);
    }
}
