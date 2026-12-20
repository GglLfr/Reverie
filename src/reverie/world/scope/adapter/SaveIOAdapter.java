package reverie.world.scope.adapter;

import arc.util.*;
import arc.util.io.*;
import mindustry.io.*;
import reverie.util.*;
import reverie.util.reflect.*;
import reverie.world.scope.adapter.SaveIOAdapter.*;

import java.io.*;

public final class SaveIOAdapter extends Adapter<SaveIOModule>{
    // NOTE: This operates on the fact that `dataBytes.size()` and `dataBytes2.size()` are not used.
    private static final StaticRefField<SaveFileReader, ReusableByteOutStream>
        SaveFileReader_byteOutput = new StaticRefField<>(SaveFileReader.class, "byteOutput"),
        SaveFileReader_byteOutput2 = new StaticRefField<>(SaveFileReader.class, "byteOutput2");

    private static final StaticRefField<SaveFileReader, Reads> SaveFileReader_chunkReads = new StaticRefField<>(SaveFileReader.class, "chunkReads");
    private static final StaticBooleanField<SaveFileReader> SaveFileReader_chunkNested = new StaticBooleanField<>(SaveFileReader.class, "chunkNested");

    @Override
    protected SaveIOModule current(SaveIOModule dst){
        if(dst == null) dst = new SaveIOModule();
        dst.byteCount1 = SaveFileReader_byteOutput.get().size();
        dst.byteCount2 = SaveFileReader_byteOutput2.get().size();
        dst.bytes1 = Iterables.copyOf(SaveFileReader_byteOutput.get().getBytes(), 0, dst.bytes1, 0, dst.byteCount1);
        dst.bytes2 = Iterables.copyOf(SaveFileReader_byteOutput2.get().getBytes(), 0, dst.bytes2, 0, dst.byteCount2);

        dst.chunkReader = SaveFileReader_chunkReads.get().input;
        dst.chunkNested = SaveFileReader_chunkNested.get();

        return dst;
    }

    @Override
    protected void apply(SaveIOModule src){
        SaveFileReader_byteOutput.get().reset();
        SaveFileReader_byteOutput.get().write(src.bytes1, 0, src.byteCount1);
        SaveFileReader_byteOutput2.get().reset();
        SaveFileReader_byteOutput2.get().write(src.bytes2, 0, src.byteCount2);

        SaveFileReader_chunkReads.get().input = src.chunkReader;
        SaveFileReader_chunkNested.set(src.chunkNested);

        src.clear();
    }

    @Override
    protected SaveIOModule create(){
        return new SaveIOModule();
    }

    public static final class SaveIOModule implements Disposable{
        private byte[] bytes1 = new byte[0], bytes2 = new byte[0];
        private int byteCount1, byteCount2;

        private DataInput chunkReader;
        private boolean chunkNested;

        @Override
        public void dispose(){
            clear();
        }

        private void clear(){
            // NOTE: `bytes1` and `bytes2` intentionally not freed here so buffers may be reused.
            byteCount1 = byteCount2 = 0;
            chunkReader = null;
            chunkNested = false;
        }
    }
}
