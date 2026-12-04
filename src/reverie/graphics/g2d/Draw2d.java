package reverie.graphics.g2d;

import arc.graphics.*;
import arc.graphics.Texture.*;
import arc.graphics.g2d.*;
import arc.util.*;
import reverie.graphics.gl.*;

import java.nio.*;

import static arc.Core.*;
import static arc.graphics.GL30.*;

public final class Draw2d{
    private static RFrameBuffer scene;
    private static final IntBuffer viewport = Buffers.newIntBuffer(4);

    private Draw2d(){
        throw new AssertionError();
    }

    /** Call once in the main-thread on non-headless applications. */
    public static void init(){
        scene = new RFrameBuffer();
        scene.getTexture().setFilter(TextureFilter.nearest, TextureFilter.nearest);
    }

    public static void withScene(SceneCons cons){
        Draw.draw(Draw.z(), () -> {
            Draw.flush();

            int prevDraw = Gl.getInt(GL_DRAW_FRAMEBUFFER_BINDING), prevRead = Gl.getInt(GL_READ_FRAMEBUFFER_BINDING);
            if(prevDraw == scene.getFramebufferHandle())
                throw new IllegalStateException("Nested withScene() is not supported");

            Gl.getIntegerv(Gl.viewport, viewport);
            int x = viewport.get(0), y = viewport.get(1), width = viewport.get(2), height = viewport.get(3);

            scene.resize(width, height);
            Gl.bindFramebuffer(GL_READ_FRAMEBUFFER, prevDraw);
            Gl.bindFramebuffer(GL_DRAW_FRAMEBUFFER, scene.getFramebufferHandle());

            boolean wasScissor = Gl.isEnabled(Gl.scissorTest);
            Gl.disable(Gl.scissorTest);

            gl30.glBlitFramebuffer(
                x, y, x + width, y + height,
                0, 0, width, height,
                Gl.colorBufferBit, Gl.nearest
            );

            if(wasScissor) Gl.enable(Gl.scissorTest);
            Gl.bindFramebuffer(GL_DRAW_FRAMEBUFFER, prevDraw);
            Gl.bindFramebuffer(GL_READ_FRAMEBUFFER, prevRead);

            cons.get(scene.getTexture(), x, y, width, height);
        });
    }

    public static void iridescent(TextureRegion region, float x, float y, float width, float height, float rotation){

    }

    public interface SceneCons{
        void get(Texture scene, int x, int y, int width, int height);
    }
}
