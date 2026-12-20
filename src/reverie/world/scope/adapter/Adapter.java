package reverie.world.scope.adapter;

import arc.struct.*;
import arc.util.*;

public abstract sealed class Adapter<T extends Disposable> implements Disposable permits
    CoreAdapter, EventsAdapter, TimeAdapter,
    GroupsAdapter, SaveIOAdapter, VarsAdapter{
    private T stored;
    private final Seq<T> stack = new Seq<>(1);

    public final void adaptCurrent(){
        stored = current(stored);
    }

    public final void createNew(){
        if(stored != null) throw new IllegalStateException("Do not call `createNew()` twice or after `adaptCurrent()`");
        stored = create();
    }

    public final void begin(){
        if(stored == null)
            throw new IllegalStateException("Uninitialized adapter, call `adaptCurrent()` or `createNew()` as appropriate");

        stack.ensureCapacity(1);

        int index = stack.size++;
        stack.set(index, current(stack.get(index)));

        apply(stored);
    }

    public final void end(){
        if(stack.size == 0) throw new IllegalStateException("Do not call `end()` without `begin()`");

        stored = current(stored);
        apply(stack.get(stack.size - 1));
        stack.size--;
    }

    public final void endAndDispose(){
        if(stack.size == 0) throw new IllegalStateException("Do not call `endAndDispose()` without `begin()`");
        try{
            stored = current(stored);
            dispose();
        }finally{
            apply(stack.get(stack.size - 1));
            stack.size--;
        }
    }

    @Override
    public final void dispose(){
        var previous = stored;
        stored = null;

        if(previous != null) previous.dispose();
    }

    /**
     * Extracts the current global modules into a local adapter state. <b>Must not throw an exception.</b>
     * @param dst Where to extract the snapshot of the current module. If {@code null}, construct a new one.
     * @return {@code dst}, or a newly constructed state object if {@code null}.
     */
    protected abstract T current(@Nullable T dst);

    /**
     * Assigns a local adapter state into the current global modules, and clears the local state. <b>Must not throw an
     * exception.</b>
     * @param src The local state previously obtained through either {@link #current(Disposable)} or {@link #create()}.
     */
    protected abstract void apply(T src);

    /**
     * Instantiates new global modules. Should this method throw an exception, all allocated resources must be freed.
     * @return A local adapter state containing <b>new</b> modules, i.e. inner isolated world scopes.
     */
    protected abstract T create();

    @Override
    public final boolean isDisposed(){
        return stored == null;
    }
}
