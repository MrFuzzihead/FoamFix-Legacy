package pl.asie.foamfix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class SmokeTestHookTest {

    private String previousEnabled;

    @Before
    public void setUp() {
        previousEnabled = System.getProperty(SmokeTestHook.ENABLE_PROPERTY);
        System.clearProperty(SmokeTestHook.ENABLE_PROPERTY);
    }

    @After
    public void tearDown() {
        if (previousEnabled == null) {
            System.clearProperty(SmokeTestHook.ENABLE_PROPERTY);
        } else {
            System.setProperty(SmokeTestHook.ENABLE_PROPERTY, previousEnabled);
        }
    }

    @Test
    public void disabledWhenPropertyIsAbsent() {
        assertFalse(SmokeTestHook.isEnabled());
    }

    @Test
    public void enabledWhenPropertyIsTrue() {
        System.setProperty(SmokeTestHook.ENABLE_PROPERTY, "true");
        assertTrue(SmokeTestHook.isEnabled());
    }

    @Test
    public void disabledWhenPropertyIsFalse() {
        System.setProperty(SmokeTestHook.ENABLE_PROPERTY, "false");
        assertFalse(SmokeTestHook.isEnabled());
    }

    @Test
    public void markerAndPropertyNamesAreStable() {
        assertEquals("foamfix.smokeTest", SmokeTestHook.ENABLE_PROPERTY);
        assertEquals("foamfix.smokeTest.delay", SmokeTestHook.DELAY_PROPERTY);
        assertEquals("FOAMFIX_SMOKE_TEST_OK", SmokeTestHook.SUCCESS_MARKER);
        assertEquals("FOAMFIX_SMOKE_TEST_FAILED", SmokeTestHook.FAILURE_MARKER);
    }
}
