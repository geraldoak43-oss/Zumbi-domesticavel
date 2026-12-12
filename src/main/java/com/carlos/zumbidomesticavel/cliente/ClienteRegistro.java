package com.carlos.zumbidomesticavel.cliente;

import com.carlos.zumbidomesticavel.ZumbiDomesticavel;

import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Só roda no lado do jogador (cliente): liga o desenho do General. */
@Mod.EventBusSubscriber(modid = ZumbiDomesticavel.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClienteRegistro {
    private ClienteRegistro() {}

    @SubscribeEvent
    public static void registrarRenderers(EntityRenderersEvent.RegisterRenderers ev) {
        ev.<Zombie>registerEntityRenderer(ZumbiDomesticavel.GENERAL.get(), ZumbiGeneralRenderer::new);
    }
}
