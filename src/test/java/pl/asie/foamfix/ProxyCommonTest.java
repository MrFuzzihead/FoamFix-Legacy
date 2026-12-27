package pl.asie.foamfix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.io.File;
import java.nio.file.Path;

import org.apache.logging.log4j.Logger;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ProxyCommonTest {

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private Logger previousLogger;
    private Logger logger;

    @Before
    public void setUp() {
        previousLogger = FoamFixMod.logger;
        logger = mock(Logger.class);
        FoamFixMod.logger = logger;
    }

    @After
    public void tearDown() {
        FoamFixMod.logger = previousLogger;
    }

    @Test
    public void safeChildFileStaysInParent() throws Exception {
        File parent = temporaryFolder.newFolder("config");

        File result = ProxyCommon.createFileSafe(parent, "foamfix.cfg");

        assertEquals(new File(parent, "foamfix.cfg").getAbsoluteFile(), result.getAbsoluteFile());
        verifyNoInteractions(logger);
    }

    @Test
    public void normalizedChildInsideParentIsAllowed() throws Exception {
        File parent = temporaryFolder.newFolder("config");
        Path parentPath = parent.toPath()
            .toAbsolutePath()
            .normalize();

        File result = ProxyCommon.createFileSafe(parent, "nested/../foamfix.cfg");

        assertTrue(
            result.toPath()
                .toAbsolutePath()
                .normalize()
                .startsWith(parentPath));
        verifyNoInteractions(logger);
    }

    @Test
    public void traversalInFileParentIsSanitized() throws Exception {
        File parent = temporaryFolder.newFolder("config");
        Path parentPath = parent.toPath()
            .toAbsolutePath()
            .normalize();

        File result = ProxyCommon.createFileSafe(parent, "../../evil.txt");

        assertTrue(
            result.toPath()
                .toAbsolutePath()
                .normalize()
                .startsWith(parentPath));
        assertFalse(
            result.getName()
                .contains("/"));
        assertFalse(
            result.getName()
                .contains("\\"));
        verify(logger).error(startsWith("Caught potential RCE attempt"), any(Throwable.class));
    }

    @Test
    public void traversalInStringParentIsSanitized() throws Exception {
        File parent = temporaryFolder.newFolder("config");
        Path parentPath = parent.toPath()
            .toAbsolutePath()
            .normalize();

        File result = ProxyCommon.createFileSafe(parent.getAbsolutePath(), "../evil.txt");

        assertTrue(
            result.toPath()
                .toAbsolutePath()
                .normalize()
                .startsWith(parentPath));
        assertFalse(
            result.getName()
                .contains("/"));
        verify(logger).error(startsWith("Caught potential RCE attempt"), any(Throwable.class));
    }
}
