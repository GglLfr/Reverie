package reverie.util;

import arc.graphics.*;
import arc.math.*;
import arc.struct.*;
import arc.util.pooling.*;
import reverie.util.collection.*;

public final class Temporaries{
    public static final Pool<BoolSeq> boolArrayPool = new ShardedPool<>(){
        @Override
        protected BoolSeq newObject(){
            return new BoolSeq(true, 0);
        }

        @Override
        protected void reset(BoolSeq object){
            object.clear();
        }
    };

    public static final Pool<FloatSeq> floatArrayPool = new ShardedPool<>(){
        @Override
        protected FloatSeq newObject(){
            return new FloatSeq(true, 0);
        }

        @Override
        protected void reset(FloatSeq object){
            object.clear();
        }
    };

    public static final Pool<Color> colorPool = new ShardedPool<>(){
        @Override
        protected Color newObject(){
            return new Color();
        }
    };

    public static final Mat mat3x3Idt = new Mat();
    public static final Pool<Mat> mat3x3Pool = new ShardedPool<>(){
        @Override
        protected Mat newObject(){
            return new Mat();
        }

        @Override
        protected void reset(Mat object){
            object.idt();
        }
    };

    private Temporaries(){
        throw new AssertionError();
    }
}
