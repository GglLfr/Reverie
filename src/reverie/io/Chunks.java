package reverie.io;

import mindustry.io.SaveFileReader.*;
import reverie.world.scope.*;

import java.io.*;
import java.util.concurrent.atomic.*;

import static reverie.util.Atomics.*;

public class Chunks implements CustomChunk{
    public static final int version = 0;

    private final AtomicBoolean writing = new AtomicBoolean(false), reading = new AtomicBoolean(false);

    @Override
    public void write(DataOutput stream) throws IOException{
        if(compareExchangeAcquire(writing, false, true)) return;
        try{
            stream.writeByte(version);
            WorldScopeIO.save(stream);
        }finally{
            setRelease(writing, false);
        }
    }

    @Override
    public void read(DataInput stream) throws IOException{
        if(compareExchangeAcquire(reading, false, true)) return;
        try{
            int ver;
            switch(ver = stream.readByte()){
                case version -> WorldScopeIO.load(stream);
                default -> throw new IOException("Invalid version " + ver);
            }
        }finally{
            setRelease(reading, false);
        }
    }
}
