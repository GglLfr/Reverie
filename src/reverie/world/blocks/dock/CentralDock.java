package reverie.world.blocks.dock;

import arc.audio.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.actions.*;
import arc.scene.ui.layout.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.world.blocks.storage.*;
import reverie.graphics.*;
import reverie.graphics.g2d.*;
import reverie.util.math.*;

import static arc.Core.*;
import static mindustry.Vars.*;
import static reverie.util.Temporaries.*;

public class CentralDock extends CoreBlock{
    public Interp
        entryDisplace = new Curve()
        .with(Interp.one, 0f, 84f, 0f, 24f)
        .with(Interp.pow2In, 84f, 120f, 24f, 1f)
        .normalize(),
        entryFuseWidth = new Curve()
            .with(Interp.circleOut, 0f, 45f, 0f, 12f)
            .with(Interp.pow5In, 45f, 120f, 12f, 0f)
            .normalize(),
        entryFuseLength = new Curve()
            .with(Interp.one, 0f, 100f, 0f, 128f)
            .with(Interp.pow2In, 100f, 120f, 128f, 48f)
            .normalize();

    public float entryFuseIntrude = 4f;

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
        protected LaunchState launch = LaunchState.not;

        @Override
        public void draw(){
            Draw.rect(region, x, y);
            Draw.rect(topRegion, x, y);

            float f = launch == LaunchState.not ? 1f : renderer.getLandTimeIn(), d = entryDisplace.apply(f);
            Draw.z(Layer.blockAdditive);
            Draw2d.iridescent(topRegion, x, y, (x, y) -> d, (x, y) -> 1f);

            if(launch != LaunchState.not){
                float wRaw = entryFuseWidth.apply(f);
                float lRaw = entryFuseLength.apply(f);

                var out = Draw2d.verticesPool.obtain();
                var c1 = colorPool.obtain();
                try{
                    for(int r = 0; r < 3; r++){
                        float scl = switch(r){
                            case 0 -> 2.4f;
                            case 1 -> 1f;
                            case 2 -> 0.85f;
                            default -> throw new AssertionError();
                        }, w = wRaw * scl, l = lRaw * scl, dl = lRaw - l;

                        c1.set(Color.white);
                        c1.a(switch(r){
                            case 0 -> 0.32f;
                            case 1 -> 0.48f;
                            case 2 -> 1f;
                            default -> throw new AssertionError();
                        });
                        float c1f = c1.toFloatBits();

                        for(int i = 0; i < 4; i++){
                            float
                                // TODO: These functions are not thread-safe.
                                lbx = x + Angles.trnsx(i * 90f, size * 4f - entryFuseIntrude + dl / 2f, -w / 2f),
                                lby = y + Angles.trnsy(i * 90f, size * 4f - entryFuseIntrude + dl / 2f, -w / 2f),

                                ltx = x + Angles.trnsx(i * 90f, size * 4f - entryFuseIntrude + dl / 2f, w / 2f),
                                lty = y + Angles.trnsy(i * 90f, size * 4f - entryFuseIntrude + dl / 2f, w / 2f),

                                rtx = x + Angles.trnsx(i * 90f, size * 4f - entryFuseIntrude + dl / 2f + l, w / 2f),
                                rty = y + Angles.trnsy(i * 90f, size * 4f - entryFuseIntrude + dl / 2f + l, w / 2f),

                                rbx = x + Angles.trnsx(i * 90f, size * 4f - entryFuseIntrude + dl / 2f + l, -w / 2f),
                                rby = y + Angles.trnsy(i * 90f, size * 4f - entryFuseIntrude + dl / 2f + l, -w / 2f);

                            // TODO: Extract this into a dedicated function in Draw2d.
                            var reg = atlas.find(r == 0 ? "circle-shadow" : "circle");
                            out[0] = lbx;
                            out[1] = lby;
                            out[2] = c1f;
                            out[3] = reg.u;
                            out[4] = reg.v;
                            out[5] = Color.clearFloatBits;

                            out[6] = rbx;
                            out[7] = rby;
                            out[8] = c1f;
                            out[9] = reg.u;
                            out[10] = reg.v2;
                            out[11] = Color.clearFloatBits;

                            out[12] = rtx;
                            out[13] = rty;
                            out[14] = c1f;
                            out[15] = reg.u2;
                            out[16] = reg.v2;
                            out[17] = Color.clearFloatBits;

                            out[18] = ltx;
                            out[19] = lty;
                            out[20] = c1f;
                            out[21] = reg.u2;
                            out[22] = reg.v;
                            out[23] = Color.clearFloatBits;

                            Draw.z(Layer.bullet - 1f);
                            Draw.blend();
                            Draw.vert(reg.texture, out, 0, out.length);

                            Draw.z(Layer.bullet - 0.9f);
                            Draw.blend(Blending.additive);
                            Draw2d.iridescent(reg.texture, out, 0, out.length, (x, y) -> 2f * d * (float)Math.exp(-Mathf.dst(x, y, this.x, this.y) / 64f), (x, y) -> 1f);
                        }
                    }
                }finally{
                    Draw2d.verticesPool.free(out);
                    colorPool.free(c1);
                    Draw.blend();
                }
            }
        }

        @Override
        public void beginLaunch(boolean launching){
            if(!launching) ui.hudfrag.shown = false;
            launch = launching ? LaunchState.launching : LaunchState.landing;
        }

        @Override
        public void endLaunch(){
            launch = LaunchState.not;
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
            camera.position.set(x, y);
            return 6f;
        }

        @Override
        protected void drawLandingThrusters(float x, float y, float rotation, float frame){}
    }

    public enum LaunchState{
        not,
        landing,
        launching
    }
}
