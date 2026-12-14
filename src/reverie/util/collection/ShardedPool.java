package reverie.util.collection;

import arc.struct.*;
import arc.util.*;
import arc.util.pooling.*;

import java.util.*;
import java.util.concurrent.atomic.*;

import static reverie.util.Atomics.*;

@SuppressWarnings("unchecked")
public abstract class ShardedPool<T> extends Pool<T>{
    private static final int lockFlag = 1 << (Integer.SIZE - 1);
    private static final int mask = ~lockFlag;

    private final ThreadLocal<Seq<T>> localStacks;
    private final int localMaxCapacity;

    private final AtomicInteger globalLength = new AtomicInteger(0);
    private T[] globalArray;
    private final int globalMaxCapacity;

    public ShardedPool(){
        this(16, 4096, Integer.MAX_VALUE);
    }

    public ShardedPool(int initialCapacity, int localMaxCapacity, int globalMaxCapacity){
        super(0, Integer.MAX_VALUE);

        if(localMaxCapacity < 1)
            throw new IllegalArgumentException("Local maximum capacity must be a positive integer");
        if(globalMaxCapacity < 1)
            throw new IllegalArgumentException("Global maximum capacity must be a positive integer");
        if(initialCapacity < 0)
            throw new IllegalArgumentException("Initial capacity must be a non-negative integer");
        if(initialCapacity > localMaxCapacity || initialCapacity > globalMaxCapacity)
            throw new IllegalArgumentException("Initial capacity must not be larger than max capacity");

        this.localStacks = Threads.local(() -> new Seq<>(initialCapacity));
        this.localMaxCapacity = localMaxCapacity;
        this.globalArray = (T[])new Object[initialCapacity];
        this.globalMaxCapacity = globalMaxCapacity;
    }

    @Override
    public T obtain(){
        T object;
        if((object = obtainLocal()) != null) return object;
        if((object = obtainGlobal()) != null) return object;
        return newObject();
    }

    protected T obtainLocal(){
        var stack = localStacks.get();
        return stack.isEmpty() ? null : stack.pop();
    }

    protected T obtainGlobal(){
        int length = getOpaque(globalLength) & mask;
        while(true){
            if(length == 0) return null; // Don't bother busy-waiting, just allocate a new one immediately.

            int newLength = length - 1, actualLength;
            if((actualLength = compareExchangeAcquire(globalLength, length, newLength | lockFlag)) != length){
                length = actualLength & mask;
                continue;
            }

            var object = globalArray[newLength];
            globalArray[newLength] = null;

            setRelease(globalLength, newLength);
            return object;
        }
    }

    @Override
    public void free(T object){
        reset(object);
        if(!freeLocal(object)) freeGlobal(object);
    }

    protected boolean freeLocal(T object){
        var stack = localStacks.get();
        if(stack.size == localMaxCapacity) return false;
        else if(stack.size == stack.items.length)
            stack.items = Arrays.copyOf(stack.items, grow(stack.items.length, localMaxCapacity));

        stack.items[stack.size++] = object;
        return true;
    }

    protected void freeGlobal(T object){
        int length = getOpaque(globalLength) & mask;
        while(true){
            if(length == globalMaxCapacity) return; // Don't bother busy-waiting, there are a lot more objects in here.

            int newLength = length + 1, actualLength;
            if((actualLength = compareExchangeAcquire(globalLength, length, newLength | lockFlag)) != length){
                length = actualLength & mask;
                continue;
            }

            int committedLength = length;
            try{
                if(globalArray.length <= length)
                    globalArray = Arrays.copyOf(globalArray, grow(globalArray.length, globalMaxCapacity));

                globalArray[length] = object;
                committedLength = newLength;
            }finally{
                setRelease(globalLength, committedLength);
            }

            return;
        }
    }

    @Override
    public void freeAll(Seq<T> objects){
        int taken = freeAllLocal(objects.items, 0, objects.size);
        if(taken < objects.size) freeAllGlobal(objects.items, taken, objects.size - taken);
    }

    protected int freeAllLocal(T[] items, int offset, int count){
        var stack = localStacks.get();
        int take = Math.min(count, localMaxCapacity - stack.size);
        if(take == 0) return 0;

        if(stack.size + take > stack.items.length)
            stack.items = Arrays.copyOf(stack.items, Math.max(stack.size + take, grow(stack.items.length, localMaxCapacity)));
        for(int i = offset, end = offset + take; i < end; i++){
            var object = items[i];
            reset(object);
            stack.items[stack.size++] = object;
        }

        return take;
    }

    protected void freeAllGlobal(T[] items, int offset, int count){
        for(int i = offset, end = offset + count; i < end; i++) reset(items[i]);

        int length = getOpaque(globalLength) & mask;
        while(true){
            if(length == globalMaxCapacity) return; // Don't bother busy-waiting, there are a lot more objects in here.

            int newLength = Math.min(length + count, globalMaxCapacity), actualLength;
            if((actualLength = compareExchangeAcquire(globalLength, length, newLength | lockFlag)) != length){
                length = actualLength & mask;
                continue;
            }

            int committedLength = length;
            try{
                if(globalArray.length <= length)
                    globalArray = Arrays.copyOf(globalArray, grow(globalArray.length, globalMaxCapacity));

                System.arraycopy(items, offset, globalArray, length, newLength - length);
                committedLength = newLength;
            }finally{
                setRelease(globalLength, committedLength);
            }

            return;
        }
    }

    @Override
    public void clear(){
        localStacks.get().clear();

        int length = getOpaque(globalLength) & mask;
        while(true){
            if(length == 0) continue;

            int actualLength;
            if((actualLength = compareExchangeAcquire(globalLength, length, lockFlag)) != length){
                length = actualLength & mask;
                continue;
            }

            Arrays.fill(globalArray, 0, length, null);

            setRelease(globalLength, 0);
            break;
        }
    }

    @Override
    public int getFree(){
        // Yes, not really accurate, but who in their right mind would care about the amount of free objects?
        return localStacks.get().size + getOpaque(globalLength) & mask;
    }

    private static int grow(int current, int max){
        if(current == 0) return Math.min(max, 8);

        int grown = (current & (1 << (Integer.SIZE - 2))) != 0 ? Integer.MAX_VALUE : current << 1;
        return Math.min(max, grown);
    }
}
