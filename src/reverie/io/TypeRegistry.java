package reverie.io;

import arc.math.geom.*;
import arc.util.*;
import arc.util.io.*;
import ent.anno.Annotations.*;

@TypeIOHandler
public final class TypeRegistry{
    private TypeRegistry(){
        throw new AssertionError();
    }

    public static void writeQuat(Writes writes, Quat quat){
        writes.f(quat.x);
        writes.f(quat.y);
        writes.f(quat.z);
        writes.f(quat.w);
    }

    public static Quat readQuat(Reads reads){
        return readQuat(reads, new Quat());
    }

    public static Quat readQuat(Reads reads, @Nullable Quat quat){
        return (quat == null ? new Quat() : quat).set(reads.f(), reads.f(), reads.f(), reads.f());
    }

    public static void writeVec3(Writes writes, Vec3 vec){
        writes.f(vec.x);
        writes.f(vec.y);
        writes.f(vec.z);
    }

    public static Vec3 readVec3(Reads reads){
        return readVec3(reads, new Vec3());
    }

    public static Vec3 readVec3(Reads reads, @Nullable Vec3 vec){
        return (vec == null ? new Vec3() : vec).set(reads.f(), reads.f(), reads.f());
    }
}
