package reverie.world.scope;

import arc.struct.*;
import arc.util.*;
import mindustry.io.*;
import mindustry.io.SaveIO.*;
import reverie.io.*;
import reverie.util.*;

import java.io.*;

import static mindustry.Vars.*;
import static reverie.world.scope.WorldScope.*;

public final class WorldScopeIO{
    public static final int revision = 0;

    private WorldScopeIO(){
        throw new AssertionError();
    }

    public static void save(DataOutput output) throws IOException{
        if(!current.isRootNoncapturing() || io)
            throw new IOException("`save()` must only be called by top-level scope nonrecursively");
        Log.debug("[Reverie] Began writing world scopes.");

        // From this point on, all errors in this function specifically are treated as false assertions, not IO.
        // I'd like to crash the game as soon as possible because subtle logic errors will cascade into worse errors.
        try(var out = new DataOutputAsStream(output)){
            io = true;
            out.writeByte(revision);

            int len = all.size, top = -1;
            out.writeInt(len);

            for(int i = 0; i < len; i++){
                if(all.get(i) != topLevel) continue;

                if(top == -1) out.writeInt(top = i);
                else throw new AssertionError("Found multiple top-level world scopes");
            }

            if(top == -1) throw new AssertionError("Found no top-level world scopes");
            for(int i = 0; i < len; i++){
                if(i == top) continue;

                var payload = new ByteArrayOutputStream();
                if(!all.get(i).with(1, () -> {
                    try{
                        // TODO: This writes unnecessary (and potentially breaking) information such as data patches as well.
                        SaveIO.write(payload, new SaveOptions());
                    }catch(RuntimeException e){
                        if(e.getCause() instanceof IOException io) throw io;
                        else throw new AssertionError("Failed to save downstream world scope", e.getCause());
                    }
                })) throw new AssertionError("Unexpected recursion");

                out.writeInt(payload.size());
                payload.writeTo(out);
            }

            Log.debug("[Reverie] Wrote @ world scopes; top-level scope was at index @.", len, top);
        }finally{
            io = false;
        }
    }

    public static void load(DataInput input) throws IOException{
        if(!current.isRootNoncapturing() || io)
            throw new IOException("`load()` must only be called by top-level scope nonrecursively");
        Log.debug("[Reverie] Began reading world scopes.");

        var prevAll = new Seq<>(all);
        all.clear();

        try(var in = new DataInputAsStream(input)){
            io = true;
            int version = in.readUnsignedByte();
            switch(version){
                case revision -> {
                    // TODO: Should I care about "malicious" saves that try to blow memory up here?
                    int len = in.readInt(), top = in.readInt();
                    if(top < 0 || top >= len)
                        throw new IOException("Invalid top-level world scope index (len: " + len + ", top: " + top + ")");

                    all.ensureCapacity(len);
                    for(int i = 0; i < len; i++){
                        if(i == top) all.add(topLevel);
                        else{
                            var scope = new WorldScope();
                            Tasks.onMain(scope::initDownstream);
                            all.add(scope);
                        }
                    }

                    for(int i = 0; i < len; i++){
                        if(i == top) continue;

                        boolean done;
                        try{
                            var buf = new byte[in.readInt()];
                            in.readFully(buf);

                            var payload = new ByteArrayInputStream(buf);
                            done = all.get(i).with(1, () -> {
                                try{
                                    // TODO: This reads unnecessary (and potentially breaking) information such as data patches as well.
                                    Tasks.onMain(() -> SaveIO.load(payload, world.context));
                                }catch(SaveException e){
                                    if(e.getCause() instanceof IOException io) throw io;
                                    else throw new IOException("Failed to load downstream world scope", e.getCause());
                                }
                            });
                        }catch(IOException e){
                            for(int j = len - 1; j >= 0; j--){
                                if(j == top) continue;

                                var scope = all.get(j);
                                try{
                                    Tasks.onMain(scope::dispose);
                                }catch(Throwable t){
                                    e.addSuppressed(t);
                                }
                            }
                            throw e;
                        }

                        if(!done) throw new IOException("Unexpected recursion");
                    }

                    Log.debug("[Reverie] Read @ world scopes; top-level scope was at index @.", len, top);
                }
                default -> throw new IOException("Unknown version " + version);
            }
        }catch(IOException e){
            all.clear();
            all.addAll(prevAll);
            throw e;
        }finally{
            io = false;
        }

        WorldScopeRef.resolve();
        for(var scope : prevAll) if(scope != current) Tasks.onMain(scope::dispose);
    }
}
