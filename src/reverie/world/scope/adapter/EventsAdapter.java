package reverie.world.scope.adapter;

import arc.*;
import arc.func.*;
import arc.struct.*;
import arc.util.*;
import reverie.util.reflect.*;
import reverie.world.scope.adapter.EventsAdapter.*;

public final class EventsAdapter extends Adapter<EventsModule>{
    private static final StaticRefField<Events, ObjectMap<Object, Seq<Cons<?>>>> Events_events = new StaticRefField<>(Events.class, "events");

    @Override
    protected EventsModule current(@Nullable EventsModule dst){
        if(dst == null) dst = new EventsModule();
        dst.events.set(Events_events.get());

        return dst;
    }

    @Override
    protected void apply(EventsModule src){
        Events_events.get().set(src.events);
        src.events.clear();
    }

    @Override
    protected EventsModule create(){
        // NOTE: The inner world scope will have no events. They are to be populated by module constructors.
        //
        //       This is, by far, *THE MOST PROBLEMATIC* part of this whole ordeal; not only did Mindustry make event
        //       listeners a global interior-mutable static final, registrations of these listeners *ARE ALSO ETERNAL*,
        //       i.e. none of them are removed after use.
        //
        //       Sure, it "makes sense" within the context of Vanilla code that never really needs to do actual state
        //       management beyond simple in-game conditions, but it sure does make my job a whole hell lot harder.
        return new EventsModule();
    }

    public static final class EventsModule implements Disposable{
        private final ObjectMap<Object, Seq<Cons<?>>> events = new ObjectMap<>();

        @Override
        public void dispose(){
            events.clear();
        }
    }
}
