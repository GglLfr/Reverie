package reverie.util.collection;

import reverie.util.*;

import java.util.*;

public class Slab<T> implements Iterable<T>{
    private T[] items;
    private int[] indices;
    private int size, free;

    private SlabIterator<T> iterFirst, iterSecond;

    public Slab(){
        this(16);
    }

    public Slab(int initialCapacity){
        this(initialCapacity, Object.class);
    }

    public Slab(int initialCapacity, Class<? super T> type){
        items = Iterables.newArray(type, initialCapacity);
        indices = new int[initialCapacity];
        size = free = 0;

        for(int i = 0; i < initialCapacity; i++) indices[i] = i + 1;
    }

    public int size(){
        return size;
    }

    public int add(T value){
        Objects.requireNonNull(value, "Slab values cannot be null.");
        int used = free;
        if(used >= indices.length){
            items = Arrays.copyOf(items, items.length * 2);
            indices = Arrays.copyOf(indices, indices.length * 2);
        }

        items[used] = value;
        free = indices[used];
        size++;

        return used;
    }

    public T remove(int index){
        var value = items[index];
        if(value == null) return null;

        indices[index] = free;
        free = index;
        size--;

        return value;
    }

    @Override
    public SlabIterator<T> iterator(){
        if(iterFirst == null) iterFirst = new SlabIterator<>();
        if(iterFirst.done) return iterFirst.reset(this);

        if(iterSecond == null) iterSecond = new SlabIterator<>();
        if(iterSecond.done) return iterSecond.reset(this);

        return new SlabIterator<T>().reset(this);
    }

    public static class SlabIterator<T> implements Iterator<T>{
        protected Slab<T> target;
        protected int index, count;
        protected boolean done = true;

        protected SlabIterator<T> reset(Slab<T> target){
            this.target = target;
            index = count = 0;
            done = false;
            return this;
        }

        @Override
        public boolean hasNext(){
            return count < target.size;
        }

        @Override
        public T next(){
            if(count == target.size) throw new NoSuchElementException();

            T element;
            while((element = target.items[index]) == null) ++index;
            ++count;

            return element;
        }

        @Override
        public void remove(){
            target.remove(index);
        }
    }
}