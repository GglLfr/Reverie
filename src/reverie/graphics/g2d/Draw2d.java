package reverie.graphics.g2d;

import arc.graphics.*;
import arc.graphics.Texture.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import arc.util.*;
import arc.util.noise.*;
import arc.util.pooling.*;
import reverie.graphics.gl.*;
import reverie.util.*;

import java.nio.*;

import static arc.Core.*;
import static arc.graphics.GL30.*;
import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.SpriteBatch.*;
import static mindustry.Vars.*;
import static reverie.util.Temporaries.*;

public final class Draw2d{
    private static RFrameBuffer scene;
    private static final IntBuffer viewport = Buffers.newIntBuffer(4);

    private static final Pool<float[]> verticesPool = new ConcurrentPool<>(){
        @Override
        protected float[] newObject(){
            return new float[4 * VERTEX_SIZE];
        }
    };

    private static final Iridescent[] iridescentStrips = {
        new Iridescent(314, Color.red, 32f, 128f, 1f / 6f),
        new Iridescent(159, Color.green, 28f, 96f, -1f / 8.4f),
        new Iridescent(261, Color.blue, 24f, 156f, 1f / 10.8f),
    };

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

    // copied from SpriteBatch#constructVertices
    public static void vertices(float[] vertices, int idx, TextureRegion region, float x, float y, float originX, float originY, float width, float height, float rotation){
        float u = region.u;
        float v = region.v2;
        float u2 = region.u2;
        float v2 = region.v;

        float color = Draw.getColorPacked();
        float mixColor = Draw.getMixColorPacked();

        if(!Mathf.zero(rotation)){
            //bottom left and top right corner points relative to origin
            float worldOriginX = x + originX;
            float worldOriginY = y + originY;
            float fx = -originX;
            float fy = -originY;
            float fx2 = width - originX;
            float fy2 = height - originY;

            // rotate
            float cos = Mathf.cosDeg(rotation);
            float sin = Mathf.sinDeg(rotation);

            float x1 = cos * fx - sin * fy + worldOriginX;
            float y1 = sin * fx + cos * fy + worldOriginY;
            float x2 = cos * fx - sin * fy2 + worldOriginX;
            float y2 = sin * fx + cos * fy2 + worldOriginY;
            float x3 = cos * fx2 - sin * fy2 + worldOriginX;
            float y3 = sin * fx2 + cos * fy2 + worldOriginY;
            float x4 = x1 + (x3 - x2);
            float y4 = y3 - (y2 - y1);

            vertices[idx] = x1;
            vertices[idx + 1] = y1;
            vertices[idx + 2] = color;
            vertices[idx + 3] = u;
            vertices[idx + 4] = v;
            vertices[idx + 5] = mixColor;

            vertices[idx + 6] = x2;
            vertices[idx + 7] = y2;
            vertices[idx + 8] = color;
            vertices[idx + 9] = u;
            vertices[idx + 10] = v2;
            vertices[idx + 11] = mixColor;

            vertices[idx + 12] = x3;
            vertices[idx + 13] = y3;
            vertices[idx + 14] = color;
            vertices[idx + 15] = u2;
            vertices[idx + 16] = v2;
            vertices[idx + 17] = mixColor;

            vertices[idx + 18] = x4;
            vertices[idx + 19] = y4;
            vertices[idx + 20] = color;
            vertices[idx + 21] = u2;
            vertices[idx + 22] = v;
            vertices[idx + 23] = mixColor;
        }else{
            float fx2 = x + width;
            float fy2 = y + height;

            vertices[idx] = x;
            vertices[idx + 1] = y;
            vertices[idx + 2] = color;
            vertices[idx + 3] = u;
            vertices[idx + 4] = v;
            vertices[idx + 5] = mixColor;

            vertices[idx + 6] = x;
            vertices[idx + 7] = fy2;
            vertices[idx + 8] = color;
            vertices[idx + 9] = u;
            vertices[idx + 10] = v2;
            vertices[idx + 11] = mixColor;

            vertices[idx + 12] = fx2;
            vertices[idx + 13] = fy2;
            vertices[idx + 14] = color;
            vertices[idx + 15] = u2;
            vertices[idx + 16] = v2;
            vertices[idx + 17] = mixColor;

            vertices[idx + 18] = fx2;
            vertices[idx + 19] = y;
            vertices[idx + 20] = color;
            vertices[idx + 21] = u2;
            vertices[idx + 22] = v;
            vertices[idx + 23] = mixColor;
        }
    }

    public static void iridescent(TextureRegion region, float x, float y){
        iridescent(region, x, y, region.width * region.scl() * xscl, region.height * region.scl() * yscl);
    }

    public static void iridescent(TextureRegion region, float x, float y, float w, float h){
        iridescent(region, x - w / 2f, y - h / 2f, 0f, 0f, w, h, 0f);
    }

    public static void iridescent(TextureRegion region, float x, float y, float originX, float originY, float width, float height, float rotation){
        var out = verticesPool.obtain();
        try{
            vertices(out, 0, region, x, y, originX, originY, width, height, rotation);
            iridescent(region.texture, out, 0, true);
        }finally{
            verticesPool.free(out);
        }
    }

    public static void iridescent(Texture texture, float[] vertices, int offset, boolean quad){
        Draw.blend(Blending.additive);

        // vertices.length >= n * SpriteBatch.VERTEX_SIZE, n = quad ? 4 : 3
        FloatSeq seqA = floatArrayPool.obtain(), seqB = floatArrayPool.obtain(), seqC = floatArrayPool.obtain(), seqD = floatArrayPool.obtain();
        var c = colorPool.obtain();
        try{
            // TODO: optimize all of these, if possible
            for(var strip : iridescentStrips){
                seqA.addAll(vertices, offset, (quad ? 4 : 3) * VERTEX_SIZE);

                float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY,
                    maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;

                for(int i = 0; i < seqA.size; i += VERTEX_SIZE){
                    float x = seqA.items[i], y = seqA.items[i + 1];
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }

                int minSliceX = Mathf.ceil(minX / strip.cut), minSliceY = Mathf.ceil(minY / strip.cut),
                    maxSliceX = Mathf.floor(maxX / strip.cut), maxSliceY = Mathf.floor(maxY / strip.cut);

                FloatSeq tmp;
                for(int y = minSliceY; y <= maxSliceY; y++){
                    // seqA: polygon to be cut horizontally
                    // -> seqB: bottom polygon
                    // -> seqD: top polygon, for cascading into seqA
                    if(y == maxSliceY){
                        tmp = seqB;
                        seqB = seqA;
                        seqA = tmp;
                    }else if(!Geometries.splitConvex(seqB, seqD, seqA.items, 0, seqA.size, VERTEX_SIZE, 0f, -1f, y * -strip.cut))
                        continue;

                    seqA.clear();
                    for(int x = minSliceX; x <= maxSliceX; x++){
                        // seqB: bottom polygon
                        // -> seqA: left polygon
                        // -> seqC: right polygon, for cascading into seqB
                        if(x == maxSliceX){
                            tmp = seqA;
                            seqA = seqB;
                            seqB = tmp;
                        }else if(!Geometries.splitConvex(seqA, seqC, seqB.items, 0, seqB.size, VERTEX_SIZE, -1f, 0f, x * -strip.cut))
                            continue;

                        seqB.clear();
                        for(int i = 0; i < seqA.size; i += VERTEX_SIZE){
                            float n = Simplex.noise3d(
                                strip.seed, 2d, 0.5d, 1d / strip.scale,
                                seqA.items[i] - camera.position.x, seqA.items[i + 1] - camera.position.y, renderer.getDisplayScale() * strip.scale / 3f
                            );
                            seqA.items[i] += 0.5f * n * Mathf.cos(Time.time * strip.timeScale);
                            seqA.items[i + 1] += 0.5f * n * Mathf.sin(Time.time * strip.timeScale);
                            seqA.items[i + 2] = c.set(Color.floatToIntColor(seqA.items[i + 2])).mul(strip.color).mulA(Interp.pow2Out.apply(n * n)).toFloatBits();
                        }
                        convex(texture, seqA.items, 0, seqA.size);

                        tmp = seqB;
                        seqB = seqC;
                        seqC = tmp;

                        seqA.clear();
                        seqC.clear();
                    }

                    tmp = seqA;
                    seqA = seqD;
                    seqD = tmp;

                    seqB.clear();
                    seqD.clear();
                }
            }
        }finally{
            floatArrayPool.free(seqA);
            floatArrayPool.free(seqB);
            floatArrayPool.free(seqC);
            floatArrayPool.free(seqD);
            colorPool.free(c);
            Draw.blend();
        }
    }

    public static void convex(Texture texture, float[] vertices, int offset, int length){
        if(length < VERTEX_SIZE) return;
        if(length % VERTEX_SIZE != 0)
            throw new IllegalArgumentException("length must be a multiple of SpriteBatch.VERTEX_SIZE (6)");

        var out = verticesPool.obtain();
        try{
            System.arraycopy(vertices, offset, out, 0, VERTEX_SIZE);
            offset += VERTEX_SIZE;
            length -= VERTEX_SIZE;

            while(length > 0){
                if(length < 2 * VERTEX_SIZE) break;

                int taken = Math.min(length, 3 * VERTEX_SIZE);
                System.arraycopy(vertices, offset, out, VERTEX_SIZE, taken);
                if(taken == 2 * VERTEX_SIZE) System.arraycopy(out, 2 * VERTEX_SIZE, out, 3 * VERTEX_SIZE, VERTEX_SIZE);

                Draw.vert(texture, out, 0, 4 * VERTEX_SIZE);
                offset += taken - VERTEX_SIZE;
                length -= taken - VERTEX_SIZE;
            }
        }finally{
            verticesPool.free(out);
        }
    }

    public interface SceneCons{
        void get(Texture scene, int x, int y, int width, int height);
    }

    private record Iridescent(int seed, Color color, float cut, float scale, float timeScale){}
}
