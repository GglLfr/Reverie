package reverie.world.scope.adapters;

import arc.struct.*;
import arc.util.pooling.Pool.*;
import mindustry.entities.*;
import mindustry.gen.*;
import reverie.util.reflect.*;
import reverie.world.scope.*;

public class GroupsAdapter implements Adapter{
    // TODO: Should `Groups.lastId` be overridden as well?
    private static final StaticRefField<Groups, Seq<Poolable>> Groups_freeQueue = new StaticRefField<>(Groups.class, "freeQueue");

    // TODO: Should `IndexableEntity__[component]` be implemented?
    //       Seeing as those only apply to Vanilla units, which I absolutely do not care about, maybe not.
    private EntityGroup<Entityc> all;
    private EntityGroup<EffectState> effect;
    private EntityGroup<Player> player;
    private EntityGroup<Bullet> bullet;
    private EntityGroup<Unit> unit;
    private EntityGroup<Building> build;
    private EntityGroup<Syncc> sync;
    private EntityGroup<Drawc> draw;
    private EntityGroup<WeatherState> weather;
    private EntityGroup<PowerGraphUpdaterc> powerGraph;

    private boolean isClearing;
    private Seq<Poolable> freeQueue;

    public GroupsAdapter(boolean current){
        all = current ? Groups.all : new EntityGroup<>(Entityc.class, false, false);
        effect = current ? Groups.effect : new EntityGroup<>(EffectState.class, false, false);
        player = current ? Groups.player : new EntityGroup<>(Player.class, false, true);
        bullet = current ? Groups.bullet : new EntityGroup<>(Bullet.class, true, false);
        unit = current ? Groups.unit : new EntityGroup<>(Unit.class, true, true);
        build = current ? Groups.build : new EntityGroup<>(Building.class, false, false);
        sync = current ? Groups.sync : new EntityGroup<>(Syncc.class, false, true);
        draw = current ? Groups.draw : new EntityGroup<>(Drawc.class, false, false);
        weather = current ? Groups.weather : new EntityGroup<>(WeatherState.class, false, false);
        powerGraph = current ? Groups.powerGraph : new EntityGroup<>(PowerGraphUpdaterc.class, false, false);

        isClearing = current && Groups.isClearing;
        freeQueue = current ? Groups_freeQueue.get() : new Seq<>();
    }

    private void swap(){
        // @formatter:off
        var _all = Groups.all; Groups.all = all; all = _all;
        var _effect = Groups.effect; Groups.effect = effect; effect = _effect;
        var _player = Groups.player; Groups.player = player; player = _player;
        var _bullet = Groups.bullet; Groups.bullet = bullet; bullet = _bullet;
        var _unit = Groups.unit; Groups.unit = unit; unit = _unit;
        var _build = Groups.build; Groups.build = build; build = _build;
        var _sync = Groups.sync; Groups.sync = sync; sync = _sync;
        var _draw = Groups.draw; Groups.draw = draw; draw = _draw;
        var _weather = Groups.weather; Groups.weather = weather; weather = _weather;
        var _powerGraph = Groups.powerGraph; Groups.powerGraph = powerGraph; powerGraph = _powerGraph;

        var _isClearing = Groups.isClearing; Groups.isClearing = isClearing; isClearing = _isClearing;
        var _freeQueue = Groups_freeQueue.get(); Groups_freeQueue.set(freeQueue); freeQueue = _freeQueue;
        // @formatter:on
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
    public void dispose(){
        Groups.clear();
    }
}
