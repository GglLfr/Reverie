package reverie.world.blocks.dock;

import arc.audio.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.scene.actions.*;
import arc.scene.ui.layout.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.world.blocks.storage.*;
import reverie.graphics.*;
import reverie.graphics.g2d.*;

import static mindustry.Vars.*;

public class CentralDock extends CoreBlock{
    public float tileDiagonal = 32f;

    public CentralDock(String name){
        super(name);
        landMusic = new Music();
        launchSound = landSound = Sounds.none;
        launchEffect = Fx.none;
        landDuration = 120f;
    }

    public class CentralDockBuild extends CoreBuild{
        @Override
        public void beginLaunch(boolean launching){
            if(!launching) ui.hudfrag.shown = false;
        }

        @Override
        public void endLaunch(){
            if(!renderer.isLaunching()){
                renderer.setScale(Scl.scl(zoomLaunch()));

                ui.hudfrag.shown = true;
                ui.hudGroup.actions(Actions.alpha(0f), Actions.fadeIn(0.1f));
            }
        }

        @Override
        public void updateLaunch(){

        }

        @Override
        public void drawLaunch(){

        }

        @Override
        public void drawLanding(float x, float y){

        }

        @Override
        public void drawLaunchGlobalZ(){
            Draw2d.withScene((scene, x, y, width, height) -> {
                Blending.disabled.apply();
                RShaders.centralDockLand.dock = CentralDock.this;
                RShaders.centralDockLand.scene = scene;
                RShaders.centralDockLand.time = renderer.getLandTimeIn();

                Draw.blit(scene, RShaders.centralDockLand);
                Blending.normal.apply();
            });
        }

        @Override
        public float launchDuration(){
            return launchDuration(renderer != null && renderer.isLaunching());
        }

        public float launchDuration(boolean launching){
            return landDuration;
        }

        @Override
        public float zoomLaunch(){
            return 4f;
        }

        @Override
        protected void drawLandingThrusters(float x, float y, float rotation, float frame){}
    }
}
