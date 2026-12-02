package reverie.world.blocks.dock;

import arc.*;
import arc.audio.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.graphics.gl.*;
import arc.scene.*;
import arc.scene.actions.*;
import arc.scene.event.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import mindustry.content.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.world.blocks.storage.*;
import reverie.graphics.*;
import reverie.graphics.gl.*;

import static arc.Core.*;
import static arc.graphics.GL30.*;
import static mindustry.Vars.*;

public class CentralDock extends CoreBlock{
    static final Seq<RFrameBuffer> bufferListeners = new Seq<>();

    static{
        Events.run(Trigger.postDraw, () -> {
            if(bufferListeners.isEmpty()) return;
            Draw.flush();

            int prevDraw = Gl.getInt(GL_DRAW_FRAMEBUFFER_BINDING), prevRead = Gl.getInt(GL_READ_FRAMEBUFFER_BINDING);
            int width, height;
            if(GLFrameBuffer.getBufferNesting() == 0){
                width = graphics.getBackBufferWidth();
                height = graphics.getBackBufferHeight();
            }else{
                //TODO query size of currently bound FBO as a best-effort fallback
                throw new UnsupportedOperationException("A framebuffer was unexpectedly still capturing the game's scene renderer. " +
                    "This behavior isn't yet supported, and is likely caused by mod incompatibilities. " +
                    "Please open an issue report at https://github.com/GglLfr/Reverie");
            }

            for(var listener : bufferListeners){
                listener.resize(width, height);
                Gl.bindFramebuffer(GL_READ_FRAMEBUFFER, prevDraw);
                Gl.bindFramebuffer(GL_DRAW_FRAMEBUFFER, listener.getFramebufferHandle());

                gl30.glBlitFramebuffer(
                    0, 0, width, height,
                    0, 0, width, height,
                    Gl.colorBufferBit, Gl.nearest
                );
            }

            Gl.bindFramebuffer(GL_DRAW_FRAMEBUFFER, prevDraw);
            Gl.bindFramebuffer(GL_READ_FRAMEBUFFER, prevRead);
        });
    }

    public float
        tileDiagonal = 40f,
        tileUncoverTimeFrom = 0.25f, tileUncoverTileTo = 1f, tileUncoverPersist = 8f;

    public CentralDock(String name){
        super(name);
        landMusic = new Music();
        launchSound = landSound = Sounds.none;
        launchEffect = Fx.none;
        landDuration = 120f;
    }

    public class CentralDockBuild extends CoreBuild{
        public RFrameBuffer buffer;
        protected Element cover;

        @Override
        public void beginLaunch(boolean launching){
            if(buffer == null){
                buffer = new RFrameBuffer(graphics.getWidth(), graphics.getHeight());
                bufferListeners.add(buffer);
            }

            if(!launching){
                // updated as well in zoomLaunch()
                ui.hudfrag.shown = false;
                ui.hudGroup.color.a = 0f;

                scene.root.addChild(cover = new Element(){
                    {
                        color.set(Color.white);

                        touchable = Touchable.disabled;
                        setFillParent(true);
                    }

                    @Override
                    public void act(float delta){
                        super.act(delta);

                        toFront();
                        if(state.isMenu()) remove();
                    }

                    @Override
                    public void draw(){
                        validate();

                        Blending.disabled.apply();
                        RShaders.centralDockLand.dock = CentralDock.this;
                        RShaders.centralDockLand.scene = buffer.getTexture();
                        RShaders.centralDockLand.time = 1f - renderer.getLandTime() / launchDuration(false);

                        Draw.blit(buffer.getTexture(), RShaders.centralDockLand);
                        Blending.normal.apply();
                    }
                });
            }
        }

        @Override
        public void endLaunch(){
            if(buffer != null){
                bufferListeners.remove(buffer);
                buffer.dispose();
                buffer = null;
            }

            scene.root.removeChild(cover);
            cover = null;

            if(!renderer.isLaunching()){
                renderer.setScale(Scl.scl(4f));

                ui.hudfrag.shown = true;
                ui.hudGroup.actions(Actions.fadeIn(0.1f));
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
