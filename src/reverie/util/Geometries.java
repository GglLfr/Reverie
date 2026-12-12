package reverie.util;

import arc.graphics.*;
import arc.math.*;
import arc.struct.*;

public final class Geometries{
    private Geometries(){
        throw new AssertionError();
    }

    public static boolean splitConvex(FloatSeq inside, FloatSeq outside, float[] points, int offset, int length, int stride, ConvexSplitLerp lerp, float hsNorX, float hsNorY, float hsDst){
        if(stride < 2) throw new IllegalArgumentException("First two elements must be x, y");
        if(length % stride != 0) throw new IllegalArgumentException("Expected a tuple of (x, y, ..) pairs");
        if(length < 3 * stride) return false;

        boolean positive = false, negative = false;
        for(int i = 0; i < length; i += stride){
            float f = points[offset + i] * hsNorX + points[offset + i + 1] * hsNorY - hsDst;
            positive |= f > 0f;
            negative |= f < 0f;
        }

        if(!positive || !negative) return false;

        float intersect1 = Float.NaN, intersect2 = Float.NaN;
        int intersect1i = 0, intersect2i = 0;

        loop:
        for(int i = 0, j = 0; i < length; i += stride){
            int next = (i + stride) % length;
            float x1 = points[offset + i], y1 = points[offset + i + 1],
                x2 = points[offset + next], y2 = points[offset + next + 1];

            float intersect = intersectSegmentHalfspace(x1, y1, x2, y2, hsNorX, hsNorY, hsDst);
            if(Float.isNaN(intersect)) continue;

            switch(j++){
                case 0 -> {
                    intersect1 = intersect;
                    intersect1i = i;
                }
                case 1 -> {
                    intersect2 = intersect;
                    intersect2i = i;
                    break loop;
                }
            }
        }

        if(Float.isNaN(intersect1) || Float.isNaN(intersect2)) return false;

        FloatSeq a, b;
        if(points[offset] * hsNorX + points[offset + 1] * hsNorY >= hsDst){
            a = inside;
            b = outside;
        }else{
            a = outside;
            b = inside;
        }

        a.addAll(points, offset, intersect1i + stride);
        int point1 = a.size;
        for(int i = 0, next1 = (intersect1i + stride) % length; i < stride; i++){
            a.add(lerp.lerp(points[offset + intersect1i + i], points[offset + next1 + i], intersect1, i));
        }
        int point2 = a.size;
        for(int i = 0; i < stride; i++){
            int next = (intersect2i + stride) % length;
            a.add(lerp.lerp(points[offset + intersect2i + i], points[offset + next + i], intersect2, i));
        }
        a.addAll(points, offset + intersect2i + stride, length - (intersect2i + stride));

        b.addAll(a.items, point1, stride);
        b.addAll(points, offset + intersect1i + stride, intersect2i - intersect1i);
        b.addAll(a.items, point2, stride);

        return true;
    }

    public static float intersectSegmentHalfspace(float x1, float y1, float x2, float y2, float hsNorX, float hsNorY, float hsDst){
        // let A = (x1, y1), B = (x2, y2), N = (hsNorX, hsNorY), d = hsDst
        //
        // P(t) = A + t(B - A),     P(0) = A, P(1) = B,      t ∈ [0, 1]
        // f(x) = N·x - d,                                f(x) < 0 means x is outside the half-space.
        //
        // f(A), f(B) < 0: both points are outside the half-space.
        // f(A), f(B) > 0: both points are inside the half-space.
        //
        // Otherwise, intersection lies somewhere:
        //          f(P(t)) = 0
        //  f(A + t(B - A)) = 0
        // N·(A + t(B - A)) = d
        //                t = -f(A) / (f(B) - f(A))

        float fa = x1 * hsNorX + y1 * hsNorY - hsDst,
            fb = x2 * hsNorX + y2 * hsNorY - hsDst;

        if((fa >= 0f) == (fb >= 0f)) return Float.NaN;
        return fa / (fa - fb);
    }

    public interface ConvexSplitLerp{
        // TODO: v9 changes texture coordinates to be 3D to include texture index.
        ConvexSplitLerp sprite = (from, to, t, vertex) -> {
            if(vertex == 2 || vertex == 5){
                int a = Color.floatToIntColor(from), b = Color.floatToIntColor(to);
                return Color.toFloatBits(
                    Mathf.lerp(Color.ri(a) / 255f, Color.ri(b) / 255f, t),
                    Mathf.lerp(Color.gi(a) / 255f, Color.gi(b) / 255f, t),
                    Mathf.lerp(Color.bi(a) / 255f, Color.bi(b) / 255f, t),
                    Mathf.lerp(Color.ai(a) / 255f, Color.ai(b) / 255f, t)
                );
            }else{
                return Mathf.lerp(from, to, t);
            }
        };

        float lerp(float from, float to, float t, int vertex);
    }
}
