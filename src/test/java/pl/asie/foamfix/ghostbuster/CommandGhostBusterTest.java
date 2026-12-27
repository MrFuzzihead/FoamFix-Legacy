package pl.asie.foamfix.ghostbuster;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import net.minecraft.command.ICommandSender;
import net.minecraft.util.IChatComponent;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class CommandGhostBusterTest {

    private final CommandGhostBuster command = new CommandGhostBuster();

    @Before
    public void setUp() {
        GhostBusterLogger.debugChunkProviding = false;
    }

    @After
    public void tearDown() {
        GhostBusterLogger.debugChunkProviding = false;
    }

    @Test
    public void commandNameAndUsageAreStable() {
        assertEquals("ghostbuster", command.getCommandName());
        assertEquals("/ghostbuster [on|off]", command.getCommandUsage(null));
    }

    @Test
    public void noArgumentsReportsCurrentStatus() {
        ICommandSender sender = mock(ICommandSender.class);

        command.processCommand(sender, new String[0]);

        assertEquals("Ghost chunkload logging status: OFF", lastMessage(sender));
        assertFalse(GhostBusterLogger.debugChunkProviding);
    }

    @Test
    public void onEnablesLogging() {
        ICommandSender sender = mock(ICommandSender.class);

        command.processCommand(sender, new String[] { "on" });

        assertTrue(GhostBusterLogger.debugChunkProviding);
        assertEquals("Ghost chunkload logging ON!", lastMessage(sender));
    }

    @Test
    public void offDisablesLogging() {
        GhostBusterLogger.debugChunkProviding = true;
        ICommandSender sender = mock(ICommandSender.class);

        command.processCommand(sender, new String[] { "off" });

        assertFalse(GhostBusterLogger.debugChunkProviding);
        assertEquals("Ghost chunkload logging OFF!", lastMessage(sender));
    }

    @Test
    public void unknownArgumentsReportStatusWithoutChangingIt() {
        GhostBusterLogger.debugChunkProviding = true;
        ICommandSender sender = mock(ICommandSender.class);

        command.processCommand(sender, new String[] { "bogus" });

        assertTrue(GhostBusterLogger.debugChunkProviding);
        assertEquals("Ghost chunkload logging status: ON", lastMessage(sender));
    }

    private static String lastMessage(ICommandSender sender) {
        ArgumentCaptor<IChatComponent> captor = ArgumentCaptor.forClass(IChatComponent.class);
        verify(sender).addChatMessage(captor.capture());
        return captor.getValue()
            .getUnformattedText();
    }
}
