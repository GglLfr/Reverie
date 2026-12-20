package reverie.world.scope.adapter;

import arc.*;
import arc.func.*;
import arc.struct.*;
import arc.util.*;
import mindustry.ai.*;
import mindustry.async.*;
import mindustry.core.*;
import mindustry.entities.*;
import mindustry.game.*;
import mindustry.service.*;
import reverie.util.reflect.*;
import reverie.world.scope.adapter.VarsAdapter.*;

import java.lang.invoke.*;
import java.util.concurrent.*;

import static mindustry.Vars.*;

public final class VarsAdapter extends Adapter<VarsModule>{
    private static final InstanceRefField<AsyncCore, Seq<Future<?>>> AsyncCore_futures = new InstanceRefField<>(AsyncCore.class, "futures");
    private static final ObjectMap<Class<? extends AsyncProcess>, Func<AsyncProcess, AsyncProcess>> processProviders = new ObjectMap<>();

    @Override
    protected VarsModule current(VarsModule dst){
        if(dst == null) dst = new VarsModule();
        dst.content = content;
        dst.state = state;
        dst.collisions = collisions;

        dst.unitPhysics = unitPhysics;
        dst.avoidance = avoidance;
        dst.asyncCoreProcesses.set(asyncCore.processes);
        dst.asyncCoreFutures.set(AsyncCore_futures.get(asyncCore));

        dst.service = service;
        dst.world = world;
        dst.spawner = spawner;
        dst.indexer = indexer;
        dst.pathfinder = pathfinder;
        dst.controlPath = controlPath;
        dst.fogControl = fogControl;

        if(!headless) dst.renderer = renderer;
        return dst;
    }

    @Override
    protected void apply(VarsModule src){
        content = src.content;
        state = src.state;
        collisions = src.collisions;

        unitPhysics = src.unitPhysics;
        avoidance = src.avoidance;
        asyncCore.processes.set(src.asyncCoreProcesses);
        AsyncCore_futures.get(asyncCore).set(src.asyncCoreFutures);

        service = src.service;
        world = src.world;
        spawner = src.spawner;
        indexer = src.indexer;
        pathfinder = src.pathfinder;
        controlPath = src.controlPath;
        fogControl = src.fogControl;

        if(!headless) renderer = src.renderer;
        src.clear();
    }

    @Override
    protected VarsModule create(){
        // NOTE: Mirror of `Vars.init()`.
        //       Skipped modules are `tree`, `net`, `waves`, `platform`, `mods`, `schematics`, `becontrol`, `assetCache`,
        //         `universe`, `maps`, `control`, `logic`, `ui`, `netServer, `netClient`.
        //       Modules handled with special approach are:
        //       - `asyncCore`, it's not overwritten but its stateful fields are cloned with best-effort basis.
        //       - `unitPhysics` and `avoidance`, ported over manually in relation to `asyncCore`.
        //       - `renderer`, it sets `Core.camera` which should be handled in another adapter instead.
        // TODO: `universe`, `logic`, and `control` register event listeners, so they must be captured.
        //       ^ `ui` shouldn't even exist.
        //       ^ Absolutely no idea what to do with `netServer` and `netClient`. They *fire* events instead of registering
        //         listeners, but subworlds must still synchronize somehow.
        var out = new VarsModule();
        out.content = content.copy();
        out.state = new GameState();
        out.collisions = new EntityCollisions();

        out.asyncCoreProcesses.add(
            out.unitPhysics = new PhysicsProcess(),
            out.avoidance = new AvoidanceProcess()
        );

        for(var process : asyncCore.processes){
            var processType = process.getClass();
            if(processType == PhysicsProcess.class || processType == AvoidanceProcess.class) continue;

            var get = processProviders.get(processType);
            if(get == null){
                var lookup = MethodHandles.lookup();
                try{
                    var copy = lookup
                        .findVirtual(processType, "copy", MethodType.methodType(processType, processType))
                        .asType(MethodType.methodType(AsyncProcess.class, AsyncProcess.class));

                    var cloned = (AsyncProcess)copy.invokeExact((AsyncProcess)process);
                    out.asyncCoreProcesses.add(cloned);
                    processProviders.put(processType, f -> {
                        try{
                            return (AsyncProcess)copy.invokeExact((AsyncProcess)process);
                        }catch(Throwable t){
                            return null;
                        }
                    });
                    continue;
                }catch(Throwable ignored){}

                try{
                    var ctor = lookup
                        .findConstructor(processType, MethodType.methodType(void.class))
                        .asType(MethodType.methodType(AsyncProcess.class));

                    var cloned = (AsyncProcess)ctor.invokeExact();
                    out.asyncCoreProcesses.add(cloned);
                    processProviders.put(processType, f -> {
                        try{
                            return (AsyncProcess)ctor.invokeExact();
                        }catch(Throwable t){
                            return null;
                        }
                    });
                    continue;
                }catch(Throwable ignored){}

                // I tried my best.
                processProviders.put(processType, f -> null);
                continue;
            }

            var cloned = get.get(process);
            if(cloned != null) out.asyncCoreProcesses.add(cloned);
        }

        out.service = new GameService();
        out.service.init();
        out.world = new World();
        out.spawner = new WaveSpawner();
        out.indexer = new BlockIndexer();
        out.pathfinder = new Pathfinder();
        out.controlPath = new ControlPathfinder();
        out.fogControl = new FogControl();

        if(!headless){
            var prevCamera = Core.camera;
            var prevRenderer = renderer;
            try{
                // TODO: These leak memory, particularly the call to `Shaders.init()`.
                out.renderer = new Renderer();
                out.renderer.init();
            }catch(Throwable t){
                out.dispose();
                throw t;
            }finally{
                Core.camera = prevCamera;
                renderer = prevRenderer;
            }
        }

        return out;
    }

    public static final class VarsModule implements Disposable{
        private ContentLoader content;
        private GameState state;
        private EntityCollisions collisions;

        private PhysicsProcess unitPhysics;
        private AvoidanceProcess avoidance;
        private final Seq<AsyncProcess> asyncCoreProcesses = new Seq<>();
        private final Seq<Future<?>> asyncCoreFutures = new Seq<>();

        private GameService service;

        private World world;
        private WaveSpawner spawner;
        private BlockIndexer indexer;
        private Pathfinder pathfinder;
        private ControlPathfinder controlPath;
        private FogControl fogControl;

        private Renderer renderer;

        @Override
        public void dispose(){
            if(renderer != null) renderer.dispose(); // TODO: Properly dispose everything.
            clear();
        }

        private void clear(){
            content = null;
            state = null;
            collisions = null;

            unitPhysics = null;
            avoidance = null;
            asyncCoreProcesses.clear();
            asyncCoreFutures.clear();

            service = null;
            world = null;
            spawner = null;
            indexer = null;
            pathfinder = null;
            controlPath = null;
            fogControl = null;

            renderer = null;
        }
    }
}
