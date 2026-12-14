package reverie.util;

import arc.func.*;
import arc.struct.*;
import arc.util.*;
import arc.util.pooling.*;
import reverie.graphics.g2d.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

import static arc.Core.*;
import static mindustry.Vars.*;
import static reverie.util.Temporaries.*;

public final class Tasks{
    private static final boolean disableMt = false; // For debugging.
    private static final ThreadLocal<Seq<Runnable>> tasks = Threads.local(() -> new Seq<>(false, 4096, Runnable.class));
    private static final ForkJoinPool pool = disableMt ? null : ForkJoinPool.commonPool();

    private static Thread mainThread;

    private Tasks(){
        throw new AssertionError();
    }

    public static void initMainThread(){
        mainThread = app.getMainThread();
        if(mainThread == null) throw new IllegalStateException("Core.app does not have a main thread");

        scope(scope -> {
            // Initialize as many thread-local states as possible.
            for(int i = 0, len = OS.cores * 4; i < len; i++)
                scope.get(() -> {
                    tasks.get();

                    primePool(boolArrayPool);
                    primePool(floatArrayPool);
                    primePool(colorPool);

                    if(!headless){
                        primePool(Draw2d.verticesPool);
                    }
                });
        });
    }

    private static <T> void primePool(Pool<T> pool){
        pool.free(pool.obtain());
    }

    public static void onMain(Runnable run){
        if(Thread.currentThread() == mainThread){
            run.run();
            return;
        }

        class Latch extends CountDownLatch{
            Throwable ex;

            Latch(){
                super(1);
            }
        }

        var latch = new Latch();
        app.post(() -> {
            try{
                run.run();
            }catch(Throwable ex){
                latch.ex = ex;
            }finally{
                latch.countDown();
            }
        });

        try{
            latch.await();
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        if(latch.ex != null) rethrowAsRuntime(latch.ex);
    }

    @SuppressWarnings("unchecked")
    public static <T> T onMainWith(Prov<T> prov){
        if(Thread.currentThread() == mainThread) return prov.get();

        record ThrowableWrapper(Throwable ex){
        }

        class Latch extends CountDownLatch{
            Object value;

            Latch(){
                super(1);
            }
        }

        var latch = new Latch();
        app.post(() -> {
            try{
                latch.value = prov.get();
            }catch(Throwable ex){
                latch.value = new ThrowableWrapper(ex);
            }finally{
                latch.countDown();
            }
        });

        try{
            latch.await();
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        if(latch.value instanceof ThrowableWrapper w) rethrowAsRuntime(w.ex);
        return (T)latch.value;
    }

    // TODO: Deadlocks can happen if `scope()` is called in the main thread *and* one of the tasks call `onMain()`.
    //       Not that it would happen in prod, but it is still a possible edge case that I might need to look into.
    public static void scope(Cons<Cons<Runnable>> scope){
        class ScopeTask extends CountedCompleter<Void>{
            final Runnable[] tasks;
            final int start, end;
            final AtomicReference<Throwable> error;

            ScopeTask(CountedCompleter<?> completer, Runnable[] tasks, int start, int end, AtomicReference<Throwable> error){
                super(completer);
                this.tasks = tasks;
                this.start = start;
                this.end = end;
                this.error = error;
            }

            @Override
            public void compute(){
                int lo = start, hi = end;
                while(hi - lo > 1){
                    int mid = (lo + hi) >>> 1;
                    addToPendingCount(1);

                    new ScopeTask(this, tasks, mid, hi, error).fork();
                    hi = mid;
                }

                try{
                    if(lo < hi) tasks[lo].run();
                }catch(Throwable t){
                    error.compareAndSet(null, t);
                }finally{
                    propagateCompletion();
                }
            }
        }

        if(pool != null){
            var stack = tasks.get();
            int start = stack.size;

            try{
                scope.get(stack::add);
                if(stack.size == start) return;
                else if(stack.size == start + 1){
                    stack.items[start].run();
                    return;
                }

                AtomicReference<Throwable> error = new AtomicReference<>(null);
                pool.invoke(new ScopeTask(null, stack.items, start, stack.size, error));

                var t = error.get();
                if(t != null) rethrowAsRuntime(t);
            }finally{
                Arrays.fill(stack.items, start, stack.size, null);
                stack.size = start;
            }
        }else{
            scope.get(Runnable::run);
        }
    }

    public static void rethrowAsRuntime(Throwable t) throws RuntimeException{
        if(t instanceof RuntimeException e) throw e;
        else if(t instanceof Error e) throw e;
        else throw new RuntimeException(t);
    }
}
