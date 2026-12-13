package com.carlos.zumbidomesticavel.cliente;

import com.carlos.zumbidomesticavel.ZumbiDomesticavel;
import com.carlos.zumbidomesticavel.ZumbiGeneral;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Desenha o General com o modelo 3D do GeckoLib. Os olhos vermelhos brilham no escuro
 * (textura zumbi_general_glowmask.png). Não desenha capacete nem armadura por cima do modelo.
 */
public class ZumbiGeneralRenderer extends GeoEntityRenderer<ZumbiGeneral> {
    public ZumbiGeneralRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new DefaultedEntityGeoModel<ZumbiGeneral>(new ResourceLocation(ZumbiDomesticavel.MODID, "zumbi_general"), true) {
            @Override
            public ResourceLocation getTextureResource(ZumbiGeneral animatable) {
                return TexturaGeneral.textura();
            }
        });
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.6F;
    }
}
