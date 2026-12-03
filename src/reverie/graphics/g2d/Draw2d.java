package reverie.graphics.g2d;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import mindustry.game.EventType.*;
import reverie.graphics.gl.*;

import static arc.Core.*;
import static arc.graphics.GL30.*;

public final class Draw2d{
    private static RFrameBuffer scene;

    private Draw2d(){
        throw new AssertionError();
    }

    /** Call once in the main-thread on non-headless applications. */
    public static void init(){
        scene = new RFrameBuffer();
        Events.run(Trigger.postDraw, () -> {
            Draw.flush();

            int prevDraw = Gl.getInt(GL_DRAW_FRAMEBUFFER_BINDING), prevRead = Gl.getInt(GL_READ_FRAMEBUFFER_BINDING);
            int width = graphics.getBackBufferWidth(), height = graphics.getBackBufferHeight();

            scene.resize(width, height);
            Gl.bindFramebuffer(GL_READ_FRAMEBUFFER, prevDraw);
            Gl.bindFramebuffer(GL_DRAW_FRAMEBUFFER, scene.getFramebufferHandle());

            gl30.glBlitFramebuffer(
                0, 0, width, height,
                0, 0, width, height,
                Gl.colorBufferBit, Gl.nearest
            );

            Gl.bindFramebuffer(GL_DRAW_FRAMEBUFFER, prevDraw);
            Gl.bindFramebuffer(GL_READ_FRAMEBUFFER, prevRead);
        });
    }

    public static Texture sceneTexture(){
        return scene.getTexture();
    }
}
