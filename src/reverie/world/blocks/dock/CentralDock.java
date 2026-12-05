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

import static arc.Core.*;
import static mindustry.Vars.*;

public class CentralDock extends CoreBlock{
    public TextureRegion topRegion;

    public CentralDock(String name){
        super(name);
        landMusic = new Music();
        launchSound = landSound = Sounds.none;
        launchEffect = Fx.none;
        landDuration = 120f;
    }

    @Override
    public void load(){
        super.load();
        topRegion = atlas.find(name + "-top");
    }

    @Override
    protected TextureRegion[] icons(){
        return new TextureRegion[]{region, topRegion};
    }

    public class CentralDockBuild extends CoreBuild{
        @Override
        public void draw(){
            Draw.rect(region, x, y);
            Draw.rect(topRegion, x, y);
            Draw2d.iridescent(topRegion, x, y); // TODO: draw it in a shared Blending.additive layer for optimization
        }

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
            if(!renderer.isLaunching()) ui.hudfrag.shown = false;
        }

        @Override
        public void drawLaunch(){
            Draw2d.withScene((scene, x, y, width, height) -> {
                Blending.disabled.apply();
                RShaders.centralDock.dock = CentralDock.this;
                RShaders.centralDock.scene = scene;
                RShaders.centralDock.time = renderer.getLandTimeIn();

                Draw.blit(scene, RShaders.centralDock);
                Blending.normal.apply();
            });
        }

        @Override
        public void drawLanding(float x, float y){}

        @Override
        public float launchDuration(){
            return launchDuration(renderer != null && renderer.isLaunching());
        }

        public float launchDuration(boolean launching){
            return landDuration;
        }

        @Override
        public float zoomLaunch(){
            return 6f;
        }

        @Override
        protected void drawLandingThrusters(float x, float y, float rotation, float frame){}
    }
}
