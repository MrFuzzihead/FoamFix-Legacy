package pl.asie.foamfix.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;

import org.junit.Test;

public class AutoClosingInputStreamTest {

    @Test
    public void closesOnSingleByteEof() throws Exception {
        TrackingInputStream tracking = new TrackingInputStream(new byte[] { 1, 2, 3 });
        AutoClosingInputStream stream = new AutoClosingInputStream(tracking);

        assertEquals(1, stream.read());
        assertEquals(2, stream.read());
        assertEquals(3, stream.read());
        assertEquals(-1, stream.read());

        assertTrue(tracking.closed);
    }

    @Test
    public void closesOnBufferEof() throws Exception {
        TrackingInputStream tracking = new TrackingInputStream(new byte[] { 1, 2, 3 });
        AutoClosingInputStream stream = new AutoClosingInputStream(tracking);
        byte[] buffer = new byte[8];

        int count = stream.read(buffer);
        assertEquals(3, count);
        assertFalse(tracking.closed);

        assertEquals(-1, stream.read(buffer));
        assertTrue(tracking.closed);
    }

    @Test
    public void explicitCloseIsIdempotent() throws Exception {
        TrackingInputStream tracking = new TrackingInputStream(new byte[0]);
        AutoClosingInputStream stream = new AutoClosingInputStream(tracking);

        stream.close();
        stream.close();

        assertEquals(1, tracking.closeCount);
    }

    private static final class TrackingInputStream extends FilterInputStream {

        private boolean closed;
        private int closeCount;

        private TrackingInputStream(byte[] data) {
            super(new ByteArrayInputStream(data));
        }

        @Override
        public void close() throws IOException {
            closed = true;
            closeCount++;
            super.close();
        }
    }
}
