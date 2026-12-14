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
    private GameState state = new GameState();
    private EntityCollisions collisions = new EntityCollisions();
    private AsyncCore asyncCore; // NOTE: `AsyncCore`'s constructor sets `Vars.unitPhysics` and `Vars.avoidance`
    private AvoidanceProcess avoidance;
    private PhysicsProcess unitPhysics;

    private World world = new World();
    private WaveSpawner spawner = new WaveSpawner();
    private BlockIndexer indexer = new BlockIndexer();
    private Pathfinder pathfinder = new Pathfinder();
    private ControlPathfinder controlPath = new ControlPathfinder();
    private FogControl fogControl = new FogControl();

    private Renderer renderer;
    // TODO: `Vars.ui` and other stuff should probably be mocked.

    public VarsAdapter(){
        if(!Vars.headless) renderer = Tasks.onMainWith(Renderer::new);

        var _avoidance = Vars.avoidance;
        var _unitPhysics = Vars.unitPhysics;
        asyncCore = new AsyncCore(); // TODO: Clone custom async processes on a best-effort basis.
        avoidance = Vars.avoidance;
        unitPhysics = Vars.unitPhysics;
        Vars.avoidance = _avoidance;
        Vars.unitPhysics = _unitPhysics;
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
        renderer.dispose();
    }
}
