package reverie.util;

import arc.func.*;
import arc.struct.*;
import arc.util.*;
import arc.util.pooling.*;
import mindustry.mod.*;
import reverie.*;
import reverie.graphics.g2d.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

import static arc.Core.*;
import static mindustry.Vars.*;
import static reverie.util.Temporaries.*;

@SuppressWarnings({"deprecation", "RedundantSuppression"}) // this one is a bit weird
public final class Tasks{                                  // Gradle thinks `Thread#getId()` is deprecated, but IntelliJ thinks it is not
    private static final boolean disableMt = false; // for debugging
    private static final ThreadLocal<Seq<Runnable>> tasks = ThreadLocal.withInitial(() -> new Seq<>(false, 4096, Runnable.class));
    private static final ForkJoinPool pool;

    private static volatile long mainThreadId = -1;

    static{
        if(!disableMt && Api.level >= Api.commonForkJoinPool){
            // invoke the method reflectively so d8 does not desugar it into a fallback common pool
            pool = Reflect.invoke(ForkJoinPool.class, "commonPool");
        }else{
            pool = null;
        }
    }

    private Tasks(){
        throw new AssertionError();
    }

    /** Safety: Must be called from {@link Mod#Mod()} off the main thread. */
    public static void initMainThread(){
        blockingPostOrNow(() -> {
            mainThreadId = Thread.currentThread().getId();
            scope(scope -> {
                // initialize as many thread-local states as possible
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

            return null;
        });
    }

    private static <T> void primePool(Pool<T> pool){
        pool.free(pool.obtain());
    }

    public static void postOrNow(Runnable run){
        if(Thread.currentThread().getId() == mainThreadId){
            run.run();
        }else{
            app.post(run);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T blockingPostOrNow(Prov<T> prov){
        var t = Thread.currentThread();
        if(t.getId() == mainThreadId){
            return prov.get();
        }else{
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

            if(latch.value instanceof ThrowableWrapper w) throw new RuntimeException(w.ex);
            return (T)latch.value;
        }
    }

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
                if(t != null) throw new RuntimeException(t);
            }finally{
                Arrays.fill(stack.items, start, stack.size, null);
                stack.size = start;
            }
        }else{
            scope.get(Runnable::run);
        }
    }
}
