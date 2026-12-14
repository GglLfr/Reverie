package reverie.world.scope.adapters;

import arc.struct.*;
import arc.util.pooling.Pool.*;
import mindustry.entities.*;
import mindustry.gen.*;
import reverie.util.reflect.*;
import reverie.world.scope.*;

public class GroupsAdapter implements Adapter{
    private static final StaticRefField<Groups, Seq<Poolable>> Groups_freeQueue = new StaticRefField<>(Groups.class, "freeQueue");

    // TODO: Should `IndexableEntity__[component]` be implemented?
    //       Seeing as those only apply to Vanilla units, which I absolutely do not care about, maybe not.
    private EntityGroup<Entityc> all = new EntityGroup<>(Entityc.class, false, false);
    private EntityGroup<EffectState> effect = new EntityGroup<>(EffectState.class, false, false);
    private EntityGroup<Player> player = new EntityGroup<>(Player.class, false, true);
    private EntityGroup<Bullet> bullet = new EntityGroup<>(Bullet.class, true, false);
    private EntityGroup<Unit> unit = new EntityGroup<>(Unit.class, true, true);
    private EntityGroup<Building> build = new EntityGroup<>(Building.class, false, false);
    private EntityGroup<Syncc> sync = new EntityGroup<>(Syncc.class, false, true);
    private EntityGroup<Drawc> draw = new EntityGroup<>(Drawc.class, false, false);
    private EntityGroup<WeatherState> weather = new EntityGroup<>(WeatherState.class, false, false);
    private EntityGroup<PowerGraphUpdaterc> powerGraph = new EntityGroup<>(PowerGraphUpdaterc.class, false, false);

    private boolean isClearing = false;
    private Seq<Poolable> freeQueue = new Seq<>();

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
    public void dispose(){}
}
