package com.carlos.zumbidomesticavel;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(ZumbiDomesticavel.MODID)
public class ZumbiDomesticavel {
    public static final String MODID = "zumbidomesticavel";

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    /** Engrenagem: troca o modo do zumbi domesticado (Neutro, Hostil, Pacífico). */
    public static final RegistryObject<Item> ENGRENAGEM =
        ITENS.register("engrenagem", () -> new Item(new Item.Properties().stacksTo(1)));

    public ZumbiDomesticavel() {
        IEventBus busDoMod = FMLJavaModLoadingContext.get().getModEventBus();
        ITENS.register(busDoMod);
        busDoMod.addListener(this::adicionarNaAbaCriativa);

        MinecraftForge.EVENT_BUS.register(new ZumbiEventos());
    }

    private void adicionarNaAbaCriativa(BuildCreativeModeTabContentsEvent ev) {
        if (ev.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            ev.accept(ENGRENAGEM);
        }
    }
}
