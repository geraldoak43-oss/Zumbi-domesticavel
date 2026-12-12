package com.carlos.zumbidomesticavel.cliente;

import com.carlos.zumbidomesticavel.ZumbiDomesticavel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

/** Desenha o General: maior que o zumbi normal e com os olhos vermelhos que brilham no escuro. */
public class ZumbiGeneralRenderer extends ZombieRenderer {
    /** 1.95 blocos (zumbi normal) x 1,28 = cerca de 2,5 blocos de altura. */
    private static final float ESCALA = 1.28F;

    public ZumbiGeneralRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        this.addLayer(new OlhosVermelhos(this));
    }

    @Override
    protected void scale(Zombie zumbi, PoseStack pose, float parcial) {
        pose.scale(ESCALA, ESCALA, ESCALA);
    }

    private static class OlhosVermelhos extends EyesLayer<Zombie, ZombieModel<Zombie>> {
        private static final RenderType OLHOS = RenderType.eyes(
            new ResourceLocation(ZumbiDomesticavel.MODID, "textures/entity/general_olhos.png"));

        OlhosVermelhos(RenderLayerParent<Zombie, ZombieModel<Zombie>> pai) {
            super(pai);
        }

        @Override
        public RenderType renderType() {
            return OLHOS;
        }
    }
}
