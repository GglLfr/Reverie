package reverie.world.scope.adapters;

import mindustry.*;
import mindustry.ai.*;
import mindustry.async.*;
import mindustry.core.*;
import mindustry.entities.*;
import mindustry.game.*;
import reverie.util.*;
import reverie.world.scope.*;

public class VarsAdapter implements Adapter{
    private GameState state;
    private EntityCollisions collisions;
    private AsyncCore asyncCore; // NOTE: `AsyncCore`'s constructor sets `Vars.unitPhysics` and `Vars.avoidance`
    private AvoidanceProcess avoidance;
    private PhysicsProcess unitPhysics;

    private World world;
    private WaveSpawner spawner;
    private BlockIndexer indexer;
    private Pathfinder pathfinder;
    private ControlPathfinder controlPath;
    private FogControl fogControl;

    private Renderer renderer;
    // TODO: `Vars.ui` and other stuff should probably be mocked.
    // TODO: `Vars.player` should probably be null, or set to a mock player that does nothing.

    public VarsAdapter(boolean current){
        state = current ? Vars.state : new GameState();
        collisions = current ? Vars.collisions : new EntityCollisions();
        if(current){
            asyncCore = Vars.asyncCore;
            avoidance = Vars.avoidance;
            unitPhysics = Vars.unitPhysics;
        }else{
            var _avoidance = Vars.avoidance;
            var _unitPhysics = Vars.unitPhysics;
            asyncCore = new AsyncCore(); // TODO: Clone custom async processes on a best-effort basis.
            avoidance = Vars.avoidance;
            unitPhysics = Vars.unitPhysics;
            Vars.avoidance = _avoidance;
            Vars.unitPhysics = _unitPhysics;
        }

        world = current ? Vars.world : new World();
        spawner = current ? Vars.spawner : new WaveSpawner();
        indexer = current ? Vars.indexer : new BlockIndexer();
        pathfinder = current ? Vars.pathfinder : new Pathfinder();
        controlPath = current ? Vars.controlPath : new ControlPathfinder();
        fogControl = current ? Vars.fogControl : new FogControl();

        renderer = current ? Vars.renderer : !Vars.headless ? Tasks.onMainWith(Renderer::new) : null;
    }

    private void swap(){
        // @formatter:off
        var _state = Vars.state; Vars.state = state; state = _state;
        var _collisions = Vars.collisions; Vars.collisions = collisions; collisions = _collisions;
        var _asyncCore = Vars.asyncCore; Vars.asyncCore = asyncCore; asyncCore = _asyncCore;
        var _avoidance = Vars.avoidance; Vars.avoidance = avoidance; avoidance = _avoidance;
        var _unitPhysics = Vars.unitPhysics; Vars.unitPhysics = unitPhysics; unitPhysics = _unitPhysics;

        var _world = Vars.world; Vars.world = world; world = _world;
        var _spawner = Vars.spawner; Vars.spawner = spawner; spawner = _spawner;
        var _indexer = Vars.indexer; Vars.indexer = indexer; indexer = _indexer;
        var _pathfinder = Vars.pathfinder; Vars.pathfinder = pathfinder; pathfinder = _pathfinder;
        var _controlPath = Vars.controlPath; Vars.controlPath = controlPath; controlPath = _controlPath;
        var _fogControl = Vars.fogControl; Vars.fogControl = fogControl; fogControl = _fogControl;

        if(!Vars.headless){
            var _renderer = Vars.renderer; Vars.renderer = renderer; renderer = _renderer;
        }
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
        // TODO: Cleanup after Anuke since he didn't make sure to dispose *everything*.
        Vars.renderer.dispose();
    }
}
