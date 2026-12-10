package com.carlos.zumbidomesticavel;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(ZumbiDomesticavel.MODID)
public class ZumbiDomesticavel {
    public static final String MODID = "zumbidomesticavel";

    public ZumbiDomesticavel() {
        MinecraftForge.EVENT_BUS.register(new ZumbiEventos());
    }
}
