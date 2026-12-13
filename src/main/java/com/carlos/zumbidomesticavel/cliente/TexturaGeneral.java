package com.carlos.zumbidomesticavel.cliente;

import java.io.InputStream;

import com.carlos.zumbidomesticavel.ZumbiDomesticavel;
import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Monta, na hora, a textura do General: usa a textura ORIGINAL do zumbi do Minecraft
 * (a que está no seu jogo / pacote de texturas) e põe a armadura do mod por cima.
 * Nada do Minecraft é copiado pro mod.
 *
 * Tamanho final: 128x128. Canto de cima à esquerda (64x64) = zumbi original.
 * Braço e perna esquerdos = cópias espelhadas do direito (como o jogo faz).
 * O resto = a armadura (general_armadura.png).
 */
public final class TexturaGeneral {
    public static final ResourceLocation ID =
        new ResourceLocation(ZumbiDomesticavel.MODID, "textures/entity/zumbi_general_atlas.png");
    private static final ResourceLocation ZUMBI =
        new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");
    private static final ResourceLocation ARMADURA =
        new ResourceLocation(ZumbiDomesticavel.MODID, "textures/entity/general_armadura.png");

    private static boolean tentou;
    private static boolean ok;

    private TexturaGeneral() {}

    public static ResourceLocation textura() {
        if (!tentou) {
            tentou = true;
            try {
                construir();
                ok = true;
            } catch (Exception e) {
                ZumbiDomesticavel.LOGGER.error("Não deu pra montar a textura do General", e);
            }
        }
        return ok ? ID : ZUMBI;
    }

    private static NativeImage ler(ResourceLocation rl) throws Exception {
        try (InputStream in = Minecraft.getInstance().getResourceManager().getResourceOrThrow(rl).open()) {
            return NativeImage.read(in);
        }
    }

    private static void construir() throws Exception {
        NativeImage zumbi = ler(ZUMBI);
        NativeImage armadura = ler(ARMADURA);
        NativeImage atlas = new NativeImage(128, 128, true);

        // 1) zumbi original no canto
        for (int y = 0; y < Math.min(64, zumbi.getHeight()); y++) {
            for (int x = 0; x < Math.min(64, zumbi.getWidth()); x++) {
                atlas.setPixelRGBA(x, y, zumbi.getPixelRGBA(x, y));
            }
        }
        // 2) braço esquerdo (64,0) e perna esquerda (80,0): espelho do direito (40,16) e (0,16)
        espelhar(atlas, 40, 16, 64, 0, 4, 12, 4);
        espelhar(atlas, 0, 16, 80, 0, 4, 12, 4);
        // 3) armadura por cima
        for (int y = 0; y < Math.min(128, armadura.getHeight()); y++) {
            for (int x = 0; x < Math.min(128, armadura.getWidth()); x++) {
                int c = armadura.getPixelRGBA(x, y);
                if ((c >>> 24) != 0) atlas.setPixelRGBA(x, y, c);
            }
        }
        zumbi.close();
        armadura.close();
        Minecraft.getInstance().getTextureManager().register(ID, new DynamicTexture(atlas));
    }

    /** Copia uma caixa (layout padrão do Minecraft) espelhada na horizontal. */
    private static void espelhar(NativeImage img, int sx, int sy, int dx, int dy, int w, int h, int d) {
        // destino.leste <- origem.oeste, destino.oeste <- origem.leste, o resto vira ele mesmo (espelhado)
        copiarEspelhado(img, sx + d + w, sy + d, dx,         dy + d, d, h); // leste <- oeste
        copiarEspelhado(img, sx,         sy + d, dx + d + w, dy + d, d, h); // oeste <- leste
        copiarEspelhado(img, sx + d,     sy + d, dx + d,     dy + d, w, h); // frente
        copiarEspelhado(img, sx + 2*d+w, sy + d, dx + 2*d+w, dy + d, w, h); // costas
        copiarEspelhado(img, sx + d,     sy,     dx + d,     dy,     w, d); // cima
        copiarEspelhado(img, sx + d + w, sy,     dx + d + w, dy,     w, d); // baixo
    }

    private static void copiarEspelhado(NativeImage img, int sx, int sy, int dx, int dy, int w, int h) {
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                img.setPixelRGBA(dx + i, dy + j, img.getPixelRGBA(sx + w - 1 - i, sy + j));
            }
        }
    }
}
