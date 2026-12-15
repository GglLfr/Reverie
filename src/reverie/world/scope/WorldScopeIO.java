package reverie.world.scope;

import arc.struct.*;
import mindustry.io.*;
import mindustry.io.SaveIO.*;
import reverie.io.*;

import java.io.*;

import static mindustry.Vars.*;
import static reverie.world.scope.WorldScope.*;

public final class WorldScopeIO{
    public static final int revision = 0;

    private WorldScopeIO(){
        throw new AssertionError();
    }

    public static void save(DataOutput output) throws IOException{
        if(!current.isTopIndependently())
            throw new IOException("`save()` must only be called by top-level scope nonrecursively");

        // From this point on, all errors in this function specifically are treated as false assertions, not IO.
        // I'd like to crash the game as soon as possible because subtle logic errors will cascade into worse errors.
        try(var out = new DataOutputAsStream(output)){
            out.writeByte(revision);

            var keys = all.keys().toSeq();
            out.writeInt(keys.size);
            for(int i = 0, len = keys.size; i < len; i++) out.writeInt(keys.items[i]);

            int top = -1;
            for(int i = 0, len = keys.size; i < len; i++){
                boolean isTop = all.get(keys.items[i]) == topLevel;
                if(isTop){
                    if(top == -1){
                        top = i;
                        out.writeBoolean(true);
                    }else throw new AssertionError("Found multiple top-level world scopes");
                }else{
                    out.writeBoolean(false);
                }
            }

            if(top == -1) throw new AssertionError("Found no top-level world scopes");
            for(int i = 0, len = keys.size; i < len; i++){
                if(i == top) continue;
                if(!all.get(keys.items[i]).with(1, () -> {
                    try{
                        SaveIO.write(out, new SaveOptions());
                    }catch(SaveException e){
                        if(e.getCause() instanceof IOException io) throw io;
                        else throw new AssertionError("Failed to save downstream world scope", e.getCause());
                    }
                })) throw new AssertionError("Unexpected recursion");
            }
        }
    }

    public static void load(DataInput input) throws IOException{
        if(!current.isTopIndependently())
            throw new IOException("`load()` must only be called by top-level scope nonrecursively");

        var prev = current;
        var prevAll = new IntMap<>(all);
        all.clear();

        try(var in = new DataInputAsStream(input)){
            int version = in.readUnsignedByte();
            switch(version){
                case revision -> {
                    // TODO: Should I care about "malicious" saves that try to blow memory up here?
                    var keys = new IntSeq(in.readInt());
                    for(int i = 0, len = keys.size = keys.items.length; i < len; i++) keys.items[i] = in.readInt();

                    int top = -1;
                    for(int i = 0, len = keys.size; i < len; i++){
                        if(in.readBoolean()){
                            if(top == -1){
                                top = i;
                            }else throw new IOException("Found multiple top-level world scopes");
                        }
                    }

                    if(top == -1) throw new IOException("Found no top-level world scopes");

                    var scopes = new WorldScope[keys.size];
                    for(int i = 0, len = scopes.length; i < len; i++){
                        scopes[i] = new WorldScope();
                        scopes[i].id = keys.items[i];

                        if(i == top) scopes[i].initTopLevel();
                        else scopes[i].initDownstream();

                        if(all.put(scopes[i].id, scopes[i]) != null)
                            throw new IOException("Duplicate world scope id " + scopes[i].id);
                    }

                    current = topLevel = scopes[top];
                    for(int i = 0, len = scopes.length; i < len; i++){
                        if(i == top) continue;

                        boolean done;
                        try{
                            done = scopes[i].with(1, () -> {
                                try{
                                    SaveIO.load(in, world.context);
                                }catch(SaveException e){
                                    if(e.getCause() instanceof IOException io) throw io;
                                    else throw new IOException("Failed to load downstream world scope", e.getCause());
                                }
                            });
                        }catch(IOException e){
                            for(int j = i; j >= 0; j--){
                                if(j == top) continue;
                                scopes[i].dispose();
                            }
                            throw e;
                        }

                        if(!done) throw new IOException("Unexpected recursion");
                    }
                }
                default -> throw new IOException("Unknown version " + version);
            }
        }catch(IOException e){
            all.clear();
            all.putAll(prevAll);
            topLevel = current = prev;
            throw e;
        }

        for(var scope : prevAll.values()){
            if(scope != prev) scope.dispose();
        }
    }
}
