package reverie.io;

import arc.struct.*;
import arc.util.*;
import mindustry.io.SaveFileReader.*;
import reverie.world.scope.*;

import java.io.*;
import java.util.concurrent.atomic.*;

import static reverie.util.Atomics.*;

public class Chunks implements CustomChunk{
    public static final int
        version = 0,
        worldScopeVersion = 0;

    private final AtomicBoolean writingWorldScopes = new AtomicBoolean(false);

    @Override
    public void write(DataOutput stream) throws IOException{
        stream.writeByte(version);
        writeWorldScopes(stream);
    }

    @Override
    public void read(DataInput stream) throws IOException{
        int ver;
        switch(ver = stream.readByte()){
            case version -> readWorldScopes(stream);
            default -> throw new IOException("Invalid version " + ver);
        }
    }

    public void writeWorldScopes(DataOutput stream) throws IOException{
        stream.writeByte(worldScopeVersion);

        // Only top-level world scopes may write the world scope list, because they're static.
        if(WorldScope.topLevel != WorldScope.current || compareExchangeAcquire(writingWorldScopes, false, true)){
            stream.writeInt(0);
            return;
        }

        try(var out = new DataOutputAsStream(stream)){
            stream.writeInt(WorldScope.all.size);
            Log.debug("Writing @ world scopes", WorldScope.all.size);
            for(var entry : WorldScope.all){
                boolean isTopLevel;

                stream.writeBoolean(isTopLevel = entry.value == WorldScope.topLevel);

                Log.debug("Writing id: @, top-level: @", entry.key, isTopLevel);
                if(isTopLevel) continue;

                stream.writeInt(entry.key);
                WorldScope.write(entry.value, out);
            }
        }finally{
            setRelease(writingWorldScopes, false);
        }
    }

    public void readWorldScopes(DataInput stream) throws IOException{
        int ver;
        switch(ver = stream.readByte()){
            case worldScopeVersion -> {
                int len = stream.readInt();
                Log.debug("Reading @ world scopes", len);
                if(len == 0) return;

                try(var in = new DataInputAsStream(stream)){
                    // NOTE: Don't clear `WorldScope.all` here, the listener on `ResetEvent` will do it.
                    IntMap<WorldScope> map = new IntMap<>();
                    for(int i = 0; i < len; i++){
                        // NOTE: This is correct because actual data only appears in top-level world scope.
                        //       `writeWorldScopes()` ensures no scope data is written when 'saving' inner scopes.
                        //       Also, `WorldScope.all` should contain *only* the top-level world scope at this point.
                        boolean isTopLevel = stream.readBoolean();
                        Log.debug("Reading top-level: @", isTopLevel);
                        if(isTopLevel) continue;

                        int id = stream.readInt();
                        Log.debug("    Reading id: @", id);
                        map.put(id, WorldScope.read(id, in));
                    }

                    WorldScope.all.putAll(map);
                }
            }
            default -> throw new IOException("Invalid version " + ver);
        }
    }

    public static class DataOutputAsStream extends OutputStream{
        protected final DataOutput output;

        public DataOutputAsStream(DataOutput output){
            this.output = output;
        }

        @Override
        public void write(int b) throws IOException{
            output.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException{
            output.write(b, off, len);
        }

        @Override
        public void close(){}
    }

    public static class DataInputAsStream extends InputStream{
        protected final DataInput input;

        public DataInputAsStream(DataInput input){
            this.input = input;
        }

        @Override
        public int read() throws IOException{
            try{
                return input.readUnsignedByte();
            }catch(EOFException e){
                return -1;
            }
        }

        @Override
        public void close(){}
    }
}
