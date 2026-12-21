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

                float cameraX = camera.position.x;
                float cameraY = camera.position.y;
                float viewWidth = camera.width;
                float viewHeight = camera.height;

                if(target.with(1, () -> {
                    var transform = new Mat(prevTrns).translate(link.x, link.y).rotate(link.rotation).scale(link.xScl, link.yScl);

                    float cos = Mathf.cosDeg(link.rotation);
                    float sin = Mathf.sinDeg(link.rotation);

                    float dx = cameraX - link.x;
                    float dy = cameraY - link.y;

                    camera.position.set(
                        (cos * dx + sin * dy) / link.xScl,
                        (-sin * dx + cos * dy) / link.yScl
                    );

                    camera.width = (Math.abs(cos) * viewWidth + Math.abs(sin) * viewHeight) / Math.abs(link.xScl);
                    camera.height = (Math.abs(sin) * viewWidth + Math.abs(cos) * viewHeight) / Math.abs(link.yScl);
                    camera.update();

                    buffer.resize(graphics.getWidth(), graphics.getHeight());
                    buffer.begin(Color.clear); // TODO: Should `renderer.clearColor` be set to `Color.clear`?
                    Draw.trans(transform);

                    Draw.trans(new Mat());
                    try{
                        renderer.draw();
                    }finally{
                        buffer.end();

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
