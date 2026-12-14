package reverie.world.scope.adapters;

import arc.struct.*;
import arc.util.*;
import arc.util.Time.*;
import reverie.util.reflect.*;
import reverie.world.scope.*;

public class TimeAdapter implements Adapter{
    private static final StaticRefField<Time, Seq<DelayRun>> Time_runs = new StaticRefField<>(Time.class, "runs");
    private static final StaticRefField<Time, Seq<DelayRun>> Time_removal = new StaticRefField<>(Time.class, "removal");
    private static final StaticRefField<Time, LongSeq> Time_marks = new StaticRefField<>(Time.class, "marks");

    // TODO: Need to override `Timer` as well.
    private Seq<DelayRun> runs;
    private Seq<DelayRun> removal;
    private LongSeq marks;

    public TimeAdapter(boolean current){
        runs = current ? Time_runs.get() : new Seq<>();
        removal = current ? Time_removal.get() : new Seq<>();
        marks = current ? Time_marks.get() : new LongSeq();
    }

    private void swap(){
        // @formatter:off
        var _runs = Time_runs.get(); Time_runs.set(runs); runs = _runs;
        var _removal = Time_removal.get(); Time_removal.set(removal); removal = _removal;
        var _marks = Time_marks.get(); Time_marks.set(marks); marks = _marks;
        // @formatter:on
    }

    // TODO: Handle delta time, among others.
    //       Should they indiscriminately follow the source-of-truth World delta time?
    @Override
    public void begin(){
        swap();
    }

    @Override
    public void end(){
        swap();
    }

    @Override
    public void dispose(){}
}
