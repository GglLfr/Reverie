package reverie.util.math;

import arc.math.*;
import arc.struct.*;

public class Curve implements Interp{
    protected final Seq<CurvePart> parts = Seq.with(new CurvePart(Interp.linear, 0f, 1f, 0f, 1f));
    protected float low = 0f, high = 1f;

    public Curve with(Interp func, float start, float end, float from, float to){
        if(Mathf.equal(start, end)) return this;
        if(start > end){
            var f = func;
            func = a -> f.apply(1f - a);

            float t = start;
            start = end;
            end = t;
        }

        low = Math.min(low, start);
        high = Math.max(high, end);

        int insert = 0, i = 0;
        for(var it = parts.iterator(); it.hasNext(); i++){
            var p = it.next();
            if(p.start >= start && p.end <= end){ // Remove previous functions that would get shadowed...
                it.remove();
            }else if(p.start <= start){           // ...while keeping them ordered ascendingly based on `start`.
                insert = i + 1;
            }
        }

        parts.insert(insert, new CurvePart(func, start, end, from, to));
        return this;
    }

    public Curve normalize(){
        for(int i = 0; i < parts.size; i++){
            var p = parts.items[i];
            parts.items[i] = new CurvePart(p.func, (p.start - low) / (high - low), (p.end - low) / (high - low), p.from, p.to);
        }
        low = 0f;
        high = 1f;
        return this;
    }

    @Override
    public float apply(float a){
        a = Mathf.clamp(a, low, high);

        var p = parts.items[0];
        for(int i = 1; i < parts.size; i++){
            var next = parts.items[i];
            if(next.start <= a && a <= next.end) p = next;
        }

        return p.func.apply(p.from, p.to, Mathf.curve(a, p.start, p.end));
    }

    protected record CurvePart(Interp func, float start, float end, float from, float to){}
}
