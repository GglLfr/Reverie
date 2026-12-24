package reverie.entities;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import arc.util.*;
import mindustry.entities.*;
import mindustry.game.EventType.*;
import mindustry.graphics.*;
import reverie.gen.*;
import reverie.graphics.g2d.*;
import reverie.graphics.gl.*;

import static arc.Core.*;
import static mindustry.Vars.*;
import static reverie.util.Temporaries.*;

public class WorldHolders{
    public final EntityGroup<WorldHolder> group = new EntityGroup<>(WorldHolder.class, false, true);
    public @Nullable RFrameBuffer linkBuffer;

    public WorldHolders(){
        Events.on(WorldLoadEvent.class, e -> {
            if(!headless){
                if(linkBuffer != null && !linkBuffer.isDisposed()) linkBuffer.dispose();
                linkBuffer = new RFrameBuffer(graphics.getWidth(), graphics.getHeight());
            }
        });

        Events.on(ResetEvent.class, e -> {
            group.clear();
            if(linkBuffer != null){
                linkBuffer.dispose();
                linkBuffer = null;
            }
        });

        Seq<WorldLink> links = new Seq<>();
        Events.run(Trigger.draw, () -> {
            if(linkBuffer == null) return;
            linkBuffer.resize(graphics.getWidth(), graphics.getHeight());

            links.clear();
            Mat prevProj = mat3x3Pool.obtain(), prevTrns = mat3x3Pool.obtain(),
                transform = mat3x3Pool.obtain(), projection = mat3x3Pool.obtain();

            try{
                group.each(e -> e instanceof WorldLink && e.ref != null, e -> {
                    var link = (WorldLink)e;
                    var target = e.ref.get();
                    if(target.isDisposed()) return;

                    float
                        focal = camera.height / (2f * (float)Math.tan(Draw2d.fov * Mathf.degRad / 2f)),
                        dst = focal - link.z,
                        perspectiveScl = focal / dst,

                        cameraX = camera.position.x, cameraY = camera.position.y,
                        viewWidth = camera.width, viewHeight = camera.height;

                    if(dst <= 0f || Mathf.equal(perspectiveScl, 0f)) return;
                    prevProj.set(Draw.proj());
                    prevTrns.set(Draw.trans());

                    if(target.with(1, () -> {
                        var buffer = link.buffer();
                        float
                            projX = cameraX + (link.x - cameraX) * perspectiveScl,
                            projY = cameraY + (link.y - cameraY) * perspectiveScl;

                        transform.idt().translate(projX, projY).scale(perspectiveScl, perspectiveScl);
                        projection.set(prevProj).mul(prevTrns).mul(transform);

                        camera.position.set(cameraX - link.x, cameraY - link.y);
                        camera.width = viewWidth / perspectiveScl;
                        camera.height = viewHeight / perspectiveScl;
                        camera.update();

                        buffer.resize(graphics.getWidth(), graphics.getHeight());
                        buffer.begin(Color.clear); // TODO: Should `renderer.clearColor` be set to `Color.clear`?

                        Draw.proj(camera.mat);
                        Draw.trans(mat3x3Idt);
                        Blending.disabled.apply();

                        try{
                            renderer.animateWater = renderer.animateShields = true; // TODO: Handle this in `VarsAdapter`.
                            renderer.draw();
                        }finally{
                            buffer.end();
                            Blending.normal.apply();

                            Draw.proj(prevProj);
                            Draw.trans(prevTrns);
                        }
                    })) links.add(link);
                });
            }finally{
                mat3x3Pool.free(prevProj);
                mat3x3Pool.free(prevTrns);
                mat3x3Pool.free(transform);
                mat3x3Pool.free(projection);
            }

            links.sort((a, b) -> Float.compare(a.z, b.z));
            linkBuffer.begin(Color.clear);
            for(var l : links){
                if(l.z > 0f) continue; // TODO: Draw above worlds to a different buffer.
                Draw.blit(l.buffer(), Shaders.screenspace);
            }
            linkBuffer.end();
        });
    }
}
