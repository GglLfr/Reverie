package reverie.world.scope.adapter;

import arc.*;
import arc.struct.*;
import arc.util.*;
import arc.util.Time.*;
import reverie.util.reflect.*;
import reverie.world.scope.adapter.TimeAdapter.*;

import static reverie.util.Reflections.*;

public final class TimeAdapter extends Adapter<TimeModule>{
    private static final StaticRefField<Time, Seq<DelayRun>> Time_runs = new StaticRefField<>(Time.class, "runs");
    private static final StaticRefField<Time, Seq<DelayRun>> Time_removal = new StaticRefField<>(Time.class, "removal");
    private static final StaticRefField<Time, LongSeq> Time_marks = new StaticRefField<>(Time.class, "marks");

    private static final StaticRefField<Timer, Object> Timer_threadLock = new StaticRefField<>(Timer.class, "threadLock");
    private static final StaticRefField<Timer, ApplicationListener> Timer_thread = new StaticRefField<>(Timer.class, ApplicationListener.class, "thread");

    private static final Class<? extends ApplicationListener> Timer_TimerThread = findClass("arc.util.Timer$TimerThread");
    private static final InstanceRefField<ApplicationListener, Files> Timer_TimerThread_files = new InstanceRefField<>(Timer_TimerThread, ApplicationListener.class, null, "files");
    private static final InstanceRefField<ApplicationListener, Seq<Timer>> Timer_TimerThread_instances = new InstanceRefField<>(Timer_TimerThread, ApplicationListener.class, null, "instances");
    private static final InstanceRefField<ApplicationListener, Timer> Timer_TimerThread_instance = new InstanceRefField<>(Timer_TimerThread, ApplicationListener.class, null, "instance");

    @Override
    protected TimeModule current(TimeModule dst){
        if(dst == null) dst = new TimeModule();

        dst.runs = Time_runs.get();
        dst.removal = Time_removal.get();
        dst.marks = Time_marks.get();

        var lock = Timer_threadLock.get();
        synchronized(lock){
            var thread = Timer_thread.get();
            if(thread != null && Timer_TimerThread_files.get(thread) == Core.files){
                dst.timerInstances.set(Timer_TimerThread_instances.get(thread));
                dst.timerInstance = Timer_TimerThread_instance.get(thread);
            }
            lock.notifyAll();
        }

        return dst;
    }

    @Override
    protected void apply(TimeModule src){
        Time_runs.set(src.runs);
        Time_removal.set(src.removal);
        Time_marks.set(src.marks);

        src.runs = src.removal = null;
        src.marks = null;

        var lock = Timer_threadLock.get();
        synchronized(lock){
            var thread = Timer_thread.get();
            if(thread != null && Timer_TimerThread_files.get(thread) == Core.files){
                Timer_TimerThread_instances.get(thread).set(src.timerInstances);
                Timer_TimerThread_instance.set(thread, src.timerInstance);

                src.timerInstances.clear();
                src.timerInstance = null;
            }
            lock.notifyAll();
        }
    }

    @Override
    protected TimeModule create(){
        var out = new TimeModule();
        out.runs = new Seq<>();
        out.removal = new Seq<>();
        out.marks = new LongSeq();

        var lock = Timer_threadLock.get();
        synchronized(lock){ // Need to immediately revert adding the timer instance to the thread.
            out.timerInstances.add(out.timerInstance = new Timer());

            var thread = Timer_thread.get();
            if(thread != null && Timer_TimerThread_files.get(thread) == Core.files){
                // Practically this should always be true, but I don't want to deal with disposals for an edge case that doesn't exist.
                Timer_TimerThread_instances.get(thread).remove(out.timerInstance, true);
                if(Timer_TimerThread_instance.get(thread) == out.timerInstance)
                    Timer_TimerThread_instance.set(thread, null);
            }
            lock.notifyAll();
        }

        return out;
    }

    public static class TimeModule implements Disposable{
        private Seq<DelayRun> runs, removal;
        private LongSeq marks;

        private final Seq<Timer> timerInstances = new Seq<>(1);
        private Timer timerInstance;

        @Override
        public void dispose(){
            if(runs != null) runs.clear();
            if(removal != null) removal.clear();
            if(marks != null) marks.clear();

            runs = removal = null;
            marks = null;

            timerInstances.clear();
            timerInstance = null;
        }
    }
}
