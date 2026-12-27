package pl.asie.foamfix.ghostbuster;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import org.junit.Test;

public class GhostBusterSafeAccessorsTest {

    @Test
    public void nonWorldAccessIsTreatedAsLoaded() {
        IBlockAccess access = mock(IBlockAccess.class);
        Block block = mock(Block.class);
        when(access.getBlock(1, 2, 3)).thenReturn(block);
        when(access.isAirBlock(1, 2, 3)).thenReturn(true);

        assertTrue(GhostBusterSafeAccessors.isAreaLoaded(access, 1, 2, 3, 4));
        assertTrue(GhostBusterSafeAccessors.isBlockLoaded(access, 1, 2, 3));
        assertSame(block, GhostBusterSafeAccessors.getBlock(access, 1, 2, 3));
        assertTrue(GhostBusterSafeAccessors.isAirBlock(access, 1, 2, 3));
    }

    @Test
    public void worldAreaCheckDelegatesToCheckChunksExist() {
        World world = mock(World.class);
        when(world.checkChunksExist(-3, 10, 5, 5, 10, 13)).thenReturn(true);

        assertTrue(GhostBusterSafeAccessors.isAreaLoaded(world, 1, 10, 9, 4));

        when(world.checkChunksExist(-3, 10, 5, 5, 10, 13)).thenReturn(false);
        assertFalse(GhostBusterSafeAccessors.isAreaLoaded(world, 1, 10, 9, 4));
    }

    @Test
    public void unloadedWorldBlockIsTreatedAsAir() {
        World world = mock(World.class);
        IChunkProvider provider = mock(IChunkProvider.class);
        when(world.getChunkProvider()).thenReturn(provider);
        when(provider.chunkExists(0, 0)).thenReturn(false);

        assertFalse(GhostBusterSafeAccessors.isBlockLoaded(world, 5, 64, 7));
        assertTrue(GhostBusterSafeAccessors.isAirBlock(world, 5, 64, 7));
        verify(world, never()).isAirBlock(5, 64, 7);
    }

    @Test
    public void loadedWorldBlockIsQueried() {
        World world = mock(World.class);
        IChunkProvider provider = mock(IChunkProvider.class);
        Block block = mock(Block.class);
        when(world.getChunkProvider()).thenReturn(provider);
        when(provider.chunkExists(0, 0)).thenReturn(true);
        when(world.getBlock(5, 64, 7)).thenReturn(block);
        when(world.isAirBlock(5, 64, 7)).thenReturn(false);

        assertTrue(GhostBusterSafeAccessors.isBlockLoaded(world, 5, 64, 7));
        assertSame(block, GhostBusterSafeAccessors.getBlock(world, 5, 64, 7));
        assertFalse(GhostBusterSafeAccessors.isAirBlock(world, 5, 64, 7));
    }
}
