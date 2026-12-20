package reverie.util;

import reverie.*;

import java.util.concurrent.atomic.*;

/** Provides a way to conditionally use atomic API that are only in Desktop Java 9+ and Android API 33+. */
public final class Atomics{
    public static final boolean hasMemoryOrder = Api.level >= Api.memoryOrder;

    private Atomics(){
        throw new AssertionError();
    }

    public static int getOpaque(AtomicInteger integer){
        if(hasMemoryOrder){
            return WithMemoryOrder.getOpaque(integer);
        }else{
            return integer.get();
        }
    }

    public static <T> T getAcquire(AtomicReference<T> ref){
        if(hasMemoryOrder){
            return WithMemoryOrder.getAcquire(ref);
        }else{
            return ref.get();
        }
    }

    public static void setRelease(AtomicInteger integer, int value){
        integer.lazySet(value);
    }

    public static <T> void setRelease(AtomicReference<T> ref, T value){
        ref.lazySet(value);
    }

    public static void setRelease(AtomicBoolean bool, boolean value){
        bool.lazySet(value);
    }

    public static int compareExchangeAcquire(AtomicInteger integer, int expected, int next){
        if(hasMemoryOrder){
            return WithMemoryOrder.compareExchangeAcquire(integer, expected, next);
        }else{
            int witness = integer.get();
            while(witness == expected){
                if(integer.compareAndSet(witness, next)) return witness;
                witness = integer.get();
            }
            return witness;
        }
    }

    public static boolean compareExchangeAcquire(AtomicBoolean bool, boolean expected, boolean next){
        if(hasMemoryOrder){
            return WithMemoryOrder.compareExchangeAcquire(bool, expected, next);
        }else{
            boolean witness = bool.get();
            while(witness == expected){
                if(bool.compareAndSet(witness, next)) return witness;
                witness = bool.get();
            }
            return witness;
        }
    }

    private static class WithMemoryOrder{
        private WithMemoryOrder(){
            throw new AssertionError();
        }

        private static int getOpaque(AtomicInteger integer){
            return integer.getOpaque();
        }

        private static <T> T getAcquire(AtomicReference<T> ref){
            return ref.getAcquire();
        }

        private static int compareExchangeAcquire(AtomicInteger integer, int expected, int next){
            return integer.compareAndExchangeAcquire(expected, next);
        }

        private static boolean compareExchangeAcquire(AtomicBoolean bool, boolean expected, boolean next){
            return bool.compareAndExchangeAcquire(expected, next);
        }
    }
}