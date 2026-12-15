package reverie.io;

import java.io.*;

public class DataInputAsStream extends InputStream implements DataInput{
    protected final DataInput input;

    public DataInputAsStream(DataInput input){
        this.input = input;
    }

    @Override
    public void readFully(byte[] b) throws IOException{
        input.readFully(b);
    }

    @Override
    public void readFully(byte[] b, int off, int len) throws IOException{
        input.readFully(b, off, len);
    }

    @Override
    public int skipBytes(int n) throws IOException{
        return input.skipBytes(n);
    }

    @Override
    public boolean readBoolean() throws IOException{
        return input.readBoolean();
    }

    @Override
    public byte readByte() throws IOException{
        return input.readByte();
    }

    @Override
    public int readUnsignedByte() throws IOException{
        return input.readUnsignedByte();
    }

    @Override
    public short readShort() throws IOException{
        return input.readShort();
    }

    @Override
    public int readUnsignedShort() throws IOException{
        return input.readUnsignedShort();
    }

    @Override
    public char readChar() throws IOException{
        return input.readChar();
    }

    @Override
    public int readInt() throws IOException{
        return input.readInt();
    }

    @Override
    public long readLong() throws IOException{
        return input.readLong();
    }

    @Override
    public float readFloat() throws IOException{
        return input.readFloat();
    }

    @Override
    public double readDouble() throws IOException{
        return input.readDouble();
    }

    @Override
    public String readLine() throws IOException{
        return input.readLine();
    }

    @Override
    public String readUTF() throws IOException{
        return input.readUTF();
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
    public int read(byte[] b, int off, int len) throws IOException{
        if(input instanceof InputStream in) return in.read(b, off, len);
        if(input instanceof RandomAccessFile f) return f.read(b, off, len);

        int read = 0;
        try{
            for(; read < len; read++) b[off + read] = input.readByte();
        }catch(EOFException e){
            return read == 0 ? -1 : read;
        }

        return read;
    }

    @Override
    public byte[] readNBytes(int len) throws IOException{
        if(input instanceof InputStream in) return in.readNBytes(len);
        return super.readNBytes(len);
    }

    @Override
    public int readNBytes(byte[] b, int off, int len) throws IOException{
        if(input instanceof InputStream in) return in.readNBytes(b, off, len);
        return super.readNBytes(b, off, len);
    }

    @Override
    public void close(){}
}
