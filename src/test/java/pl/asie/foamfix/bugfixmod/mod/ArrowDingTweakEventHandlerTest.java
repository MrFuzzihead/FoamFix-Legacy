package pl.asie.foamfix.bugfixmod.mod;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.withSettings;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import org.junit.Test;

public class ArrowDingTweakEventHandlerTest {

    private final ArrowDingTweakEventHandler handler = new ArrowDingTweakEventHandler();

    @Test
    public void arrowHittingMobSendsDingToPlayerShooter() {
        EntityLivingBase victim = mock(EntityLivingBase.class, withSettings().extraInterfaces(IMob.class));
        EntityPlayerMP shooter = mock(EntityPlayerMP.class);
        NetHandlerPlayServer connection = mock(NetHandlerPlayServer.class);
        shooter.playerNetServerHandler = connection;

        handler.mobDing(new LivingHurtEvent(victim, new EntityDamageSource("arrow", shooter), 1.0F));

        verify(connection).sendPacket(any(S2BPacketChangeGameState.class));
    }

    @Test
    public void nonMobVictimDoesNotSendDing() {
        EntityLivingBase victim = mock(EntityLivingBase.class);
        EntityPlayerMP shooter = mock(EntityPlayerMP.class);
        NetHandlerPlayServer connection = mock(NetHandlerPlayServer.class);
        shooter.playerNetServerHandler = connection;

        handler.mobDing(new LivingHurtEvent(victim, new EntityDamageSource("arrow", shooter), 1.0F));

        verifyNoInteractions(connection);
    }

    @Test
    public void nonPlayerShooterDoesNotSendDing() {
        EntityLivingBase victim = mock(EntityLivingBase.class, withSettings().extraInterfaces(IMob.class));
        Entity shooter = mock(Entity.class);

        handler.mobDing(new LivingHurtEvent(victim, new EntityDamageSource("arrow", shooter), 1.0F));
    }

    @Test
    public void nonArrowDamageDoesNotSendDing() {
        EntityLivingBase victim = mock(EntityLivingBase.class, withSettings().extraInterfaces(IMob.class));
        EntityPlayerMP shooter = mock(EntityPlayerMP.class);
        NetHandlerPlayServer connection = mock(NetHandlerPlayServer.class);
        shooter.playerNetServerHandler = connection;

        handler.mobDing(new LivingHurtEvent(victim, new EntityDamageSource("mob", shooter), 1.0F));

        verifyNoInteractions(connection);
    }

    @Test
    public void nonEntityDamageSourceDoesNotSendDing() {
        EntityLivingBase victim = mock(EntityLivingBase.class, withSettings().extraInterfaces(IMob.class));
        DamageSource source = mock(DamageSource.class);
        org.mockito.Mockito.when(source.getDamageType())
            .thenReturn("arrow");

        handler.mobDing(new LivingHurtEvent(victim, source, 1.0F));
    }
}
