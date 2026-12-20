package reverie.world.scope.adapter;

import arc.struct.*;
import arc.util.*;
import arc.util.pooling.Pool.*;
import mindustry.entities.*;
import mindustry.gen.*;
import reverie.util.reflect.*;
import reverie.world.scope.adapter.GroupsAdapter.*;

public final class GroupsAdapter extends Adapter<GroupsModule>{
    private static final StaticRefField<Groups, Seq<Poolable>> Groups_freeQueue = new StaticRefField<>(Groups.class, "freeQueue");

    @Override
    protected GroupsModule current(GroupsModule dst){
        if(dst == null) dst = new GroupsModule();
        dst.all = Groups.all;
        dst.effect = Groups.effect;
        dst.player = Groups.player;
        dst.bullet = Groups.bullet;
        dst.unit = Groups.unit;
        dst.build = Groups.build;
        dst.sync = Groups.sync;
        dst.draw = Groups.draw;
        dst.weather = Groups.weather;
        dst.powerGraph = Groups.powerGraph;

        dst.freeQueue = Groups_freeQueue.get();
        dst.isClearing = Groups.isClearing;

        return dst;
    }

    @Override
    protected void apply(GroupsModule src){
        Groups.all = src.all;
        Groups.effect = src.effect;
        Groups.player = src.player;
        Groups.bullet = src.bullet;
        Groups.unit = src.unit;
        Groups.build = src.build;
        Groups.sync = src.sync;
        Groups.draw = src.draw;
        Groups.weather = src.weather;
        Groups.powerGraph = src.powerGraph;

        Groups_freeQueue.set(src.freeQueue);
        Groups.isClearing = src.isClearing;

        src.clear();
    }

    @Override
    protected GroupsModule create(){
        // Mirror of `Groups.init()`.
        var out = new GroupsModule();
        out.all = new EntityGroup<>(Entityc.class, false, false);
        out.effect = new EntityGroup<>(EffectState.class, false, false);
        out.player = new EntityGroup<>(Player.class, false, true);
        out.bullet = new EntityGroup<>(Bullet.class, true, false);
        out.unit = new EntityGroup<>(Unit.class, true, true);
        out.build = new EntityGroup<>(Building.class, false, false);
        out.sync = new EntityGroup<>(Syncc.class, false, true);
        out.draw = new EntityGroup<>(Drawc.class, false, false);
        out.weather = new EntityGroup<>(WeatherState.class, false, false);
        out.powerGraph = new EntityGroup<>(PowerGraphUpdaterc.class, false, false);

        out.freeQueue = new Seq<>();
        out.isClearing = false;

        return out;
    }

    public static final class GroupsModule implements Disposable{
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

        private Seq<Poolable> freeQueue;
        private boolean isClearing;

        @Override
        public void dispose(){
            if(all != null) all.clear();
            if(effect != null) effect.clear();
            if(player != null) player.clear();
            if(bullet != null) bullet.clear();
            if(unit != null) unit.clear();
            if(build != null) build.clear();
            if(sync != null) sync.clear();
            if(draw != null) draw.clear();
            if(weather != null) weather.clear();
            if(powerGraph != null) powerGraph.clear();
            if(freeQueue != null) freeQueue.clear();
            clear();
        }

        private void clear(){
            all = null;
            effect = null;
            player = null;
            bullet = null;
            unit = null;
            build = null;
            sync = null;
            draw = null;
            weather = null;
            powerGraph = null;
            freeQueue = null;
        }
    }
}
