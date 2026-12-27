package pl.asie.foamfix;

import static org.junit.Assert.assertNull;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.lookup.JndiLookup;
import org.junit.Test;

/**
 * The old global Log4J logger-wrapper ASM patch is gone; this project depends on GTNH's log4j 2.0-beta9-fixed
 * where JNDI lookups are already neutralized. Guard against a dependency change reintroducing the lookup.
 */
public class Log4jMitigationTest {

    @Test
    public void jndiLookupIsNeutralized() {
        JndiLookup lookup = new JndiLookup();

        assertNull(lookup.lookup("ldap://example.invalid/a"));
        assertNull(lookup.lookup((LogEvent) null, "ldap://example.invalid/a"));
    }
}
