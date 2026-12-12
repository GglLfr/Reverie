package reverie.world.scope.adapters;

import arc.*;
import arc.func.*;
import arc.struct.*;
import reverie.util.reflect.*;
import reverie.world.scope.*;

public class EventsAdapter implements Adapter{
    private static final StaticRefField<Events, ObjectMap<Object, Seq<Cons<?>>>> Events_events = new StaticRefField<>(Events.class, "events");

    private ObjectMap<Object, Seq<Cons<?>>> tmp = new ObjectMap<>(), events = new ObjectMap<>();

    private void swap(){
        // TODO: It would be even faster if I reflectively swap all the fields in both object maps.
        //       Would need to check if both types are *exactly* ObjectMap, however.
        tmp.putAll(Events_events.get());
        Events_events.get().set(events);

        var _prev = events;
        events = tmp;
        tmp = _prev;
        tmp.clear();
    }

    @Override
    public void begin(){
        swap();
    }

    @Override
    public void end(){
        swap();
    }
}
