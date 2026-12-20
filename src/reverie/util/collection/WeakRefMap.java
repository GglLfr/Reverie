package reverie.util.collection;

import arc.func.*;
import arc.struct.*;
import arc.util.*;

import java.lang.ref.*;

public class WeakRefMap<K, V>{
    private final ReferenceQueue<K> queue = new ReferenceQueue<>();
    // NOTE: `put()` *must* supply a key of type `Key<K>`, while `get()` and others allow both `K` and `Key<K>`.
    private final ObjectMap<Object, V> backing = new ObjectMap<>(){
        // NOTE: The only reason this works is that `locateKey()`, which is annoyingly package-private, calls `equals()`
        //       on the *stored* key, which in this case is guaranteed to have the type `Keys<K>`.
        //
        //       The map key type itself is however defined as `Object` so we can match against `K` instead of `Keys<K>`.
        //       This avoids having to allocate a `Key<K>` everytime a lookup is done.
        @Override
        protected int place(Object item){
            int hash = item instanceof Key<?> key ? key.hash : System.identityHashCode(item);
            return (int)(hash * 0x9e3779b97f4a7c15L >>> shift);
        }
    };

    public void clean() throws InterruptedException{
        while(true){
            var stale = queue.remove();
            synchronized(backing){
                backing.remove(stale);
            }
        }
    }

    public void tryClean(){
        Reference<? extends K> stale;
        while((stale = queue.poll()) != null){
            synchronized(backing){
                backing.remove(stale);
            }
        }
    }

    public @Nullable V put(K key, @Nullable V value){
        if(key == null) throw new IllegalArgumentException("key cannot be null.");
        synchronized(backing){
            return backing.put(new Key<>(key, queue), value);
        }
    }

    public @Nullable V get(K key){
        synchronized(backing){
            return backing.get(key);
        }
    }

    public V get(K key, Prov<V> ifMissing){
        synchronized(backing){
            var value = backing.get(key);
            if(value == null) backing.put(new Key<>(key, queue), value = ifMissing.get());

            return value;
        }
    }

    public @Nullable V remove(K key){
        synchronized(backing){
            return backing.remove(key);
        }
    }

    private static final class Key<K> extends WeakReference<K>{
        private final int hash;

        private Key(K referent, ReferenceQueue<K> queue){
            super(referent, queue);
            hash = System.identityHashCode(referent);
        }

        @Override
        public int hashCode(){
            return hash;
        }

        @Override
        public boolean equals(Object obj){
            if(this == obj) return true;

            var key = get();
            if(key == null) return false;

            return key == (obj instanceof Key<?> weak ? weak.get() : obj);
        }
    }
}
