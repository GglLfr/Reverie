package reverie.world.scope.adapters;

import arc.*;
import arc.func.*;
import arc.struct.*;
import reverie.util.reflect.*;
import reverie.world.scope.*;

public class EventsAdapter implements Adapter{
    // TODO: Is this even necessary/guaranteed to not be detrimental? The main concern in the first place is memory leak
    //       due to unremoved events from global modules.
    //       Another solution would be to somehow track all the added events after `begin()`, and remove them in `end()`.
    private static final StaticRefField<Events, ObjectMap<Object, Seq<Cons<?>>>> Events_events = new StaticRefField<>(Events.class, "events");

    private ObjectMap<Object, Seq<Cons<?>>> tmp = new ObjectMap<>(), events;

    public EventsAdapter(boolean current){
        events = current ? Events_events.get() : new ObjectMap<>();
    }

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

    @Override
    public void dispose(){}
}
