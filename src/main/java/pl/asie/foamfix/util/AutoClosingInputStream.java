package pl.asie.foamfix.util;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Closes the wrapped stream as soon as the reader reaches EOF. Used by the JarDiscoverer mixin so the
 * jar entry stream handed to ASMModParser is released as soon as the parser has read it completely.
 */
public class AutoClosingInputStream extends FilterInputStream {

    private boolean closed;

    public AutoClosingInputStream(InputStream in) {
        super(in);
    }

    @Override
    public int read() throws IOException {
        int value = super.read();
        if (value == -1) closeOnEof();
        return value;
    }

    @Override
    public int read(byte[] buffer) throws IOException {
        int count = super.read(buffer);
        if (count == -1) closeOnEof();
        return count;
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {
        int count = super.read(buffer, offset, length);
        if (count == -1) closeOnEof();
        return count;
    }

    @Override
    public void close() throws IOException {
        if (closed) return;
        closed = true;
        super.close();
    }

    private void closeOnEof() {
        try {
            close();
        } catch (IOException ignored) {
            // The parser is already done with the stream; a close failure has no recovery path.
        }
    }
}
