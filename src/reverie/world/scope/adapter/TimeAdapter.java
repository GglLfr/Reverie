package reverie.world.scope.adapter;

import arc.struct.*;
import arc.util.*;
import arc.util.Time.*;
import reverie.util.reflect.*;
import reverie.world.scope.adapter.TimeAdapter.*;

public final class TimeAdapter extends Adapter<TimeModule>{
    // TODO: Do something about `Timers` as well.
    private static final StaticRefField<Time, Seq<DelayRun>> Time_runs = new StaticRefField<>(Time.class, "runs");
    private static final StaticRefField<Time, Seq<DelayRun>> Time_removal = new StaticRefField<>(Time.class, "removal");
    private static final StaticRefField<Time, LongSeq> Time_marks = new StaticRefField<>(Time.class, "marks");

    @Override
    protected TimeModule current(TimeModule dst){
        if(dst == null) dst = new TimeModule();
        dst.runs = Time_runs.get();
        dst.removal = Time_removal.get();
        dst.marks = Time_marks.get();
        return dst;
    }

    @Override
    protected void apply(TimeModule src){
        Time_runs.set(src.runs);
        Time_removal.set(src.removal);
        Time_marks.set(src.marks);
    }

    @Override
    protected TimeModule create(){
        var out = new TimeModule();
        out.runs = new Seq<>();
        out.removal = new Seq<>();
        out.marks = new LongSeq();
        return out;
    }

    public static class TimeModule implements Disposable{
        private Seq<DelayRun> runs, removal;
        private LongSeq marks;

        @Override
        public void dispose(){
            if(runs != null) runs.clear();
            if(removal != null) removal.clear();
            if(marks != null) marks.clear();
        }
    }
}
