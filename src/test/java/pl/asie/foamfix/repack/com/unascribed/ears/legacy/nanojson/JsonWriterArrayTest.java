package pl.asie.foamfix.repack.com.unascribed.ears.legacy.nanojson;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class JsonWriterArrayTest {

    @Test
    public void serializesObjectArrays() {
        String json = JsonWriter.string()
            .array()
            .value(new String[] { "a", "b" })
            .end()
            .done();

        assertEquals("[[\"a\",\"b\"]]", json);
    }

    @Test
    public void serializesPrimitiveArrays() {
        String json = JsonWriter.string()
            .array()
            .value(new int[] { 1, 2, 3 })
            .value(new boolean[] { true, false })
            .end()
            .done();

        assertEquals("[[1,2,3],[true,false]]", json);
    }

    @Test
    public void serializesArraysAsObjectValues() {
        String json = JsonWriter.string()
            .object()
            .value("ints", new int[] { 4, 5 })
            .value("names", new String[] { "x" })
            .end()
            .done();

        assertEquals("{\"ints\":[4,5],\"names\":[\"x\"]}", json);
    }
}
