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

import java.util.*;

import static arc.Core.*;
import static mindustry.Vars.*;

public class WorldHolders{
    private static final Comparator<WorldLink> linkSorter = Structs.comparingFloat(l -> l.z);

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
            group.each(e -> e instanceof WorldLink && e.ref != null, e -> {
                var link = (WorldLink)e;
                var target = e.ref.get();
                if(target.isDisposed()) return;

                var buffer = link.buffer();

                // TODO: Pool these matrices.
                Mat prevProj = new Mat(Draw.proj()), prevTrns = new Mat(Draw.trans());
                float
                    focal = camera.height / (2f * (float)Math.tan(Draw2d.fov * Mathf.degRad / 2f)),
                    dst = focal - link.z,
                    perspectiveScl = focal / dst,
                    sx = link.xScl * perspectiveScl, sy = link.yScl * perspectiveScl,

                    cameraX = camera.position.x, cameraY = camera.position.y,
                    viewWidth = camera.width, viewHeight = camera.height,

                    projX = cameraX + (link.x - cameraX) * perspectiveScl,
                    projY = cameraY + (link.y - cameraY) * perspectiveScl;

                if(dst <= 0f || Mathf.equal(sx, 0f) || Mathf.equal(sy, 0f)) return;
                if(target.with(1, () -> {
                    var transform = new Mat().translate(projX, projY).rotate(link.rotation).scale(sx, sy);
                    var projection = new Mat(prevProj).mul(prevTrns).mul(transform);
                    var previousCamera = camera;
                    camera = new Camera(){
                        @Override
                        public void update(){
                            super.update();
                            mat.set(projection);
                            inv.set(mat).inv();
                        }
                    };

                    float
                        cos = Mathf.cosDeg(link.rotation), sin = Mathf.sinDeg(link.rotation),
                        dx = cameraX - projX, dy = cameraY - projY;

                    camera.position.set(
                        (cos * dx + sin * dy) / sx,
                        (-sin * dx + cos * dy) / sy
                    );

                    camera.width = (Math.abs(cos) * viewWidth + Math.abs(sin) * viewHeight) / Math.abs(sx);
                    camera.height = (Math.abs(sin) * viewWidth + Math.abs(cos) * viewHeight) / Math.abs(sy);
                    camera.update();

                    buffer.resize(graphics.getWidth(), graphics.getHeight());
                    buffer.begin(Color.clear); // TODO: Should `renderer.clearColor` be set to `Color.clear`?

                    Draw.trans(new Mat());
                    Blending.disabled.apply();

                    try{
                        renderer.animateWater = renderer.animateShields = true; // TODO: Handle this in `VarsAdapter`.
                        renderer.draw();
                    }finally{
                        buffer.end();
                        Blending.normal.apply();

                        camera = previousCamera;
                        Draw.proj(prevProj);
                        Draw.trans(prevTrns);
                    }
                })) links.add(link);
            });

            links.sort(linkSorter);
            linkBuffer.begin(Color.clear);
            for(var l : links){
                if(l.z > 0f) continue; // TODO: Draw above worlds to a different buffer.
                Draw.blit(l.buffer(), Shaders.screenspace);
            }
            linkBuffer.end();
        });
    }
}
