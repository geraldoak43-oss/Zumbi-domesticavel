package com.carlos.zumbidomesticavel;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(ZumbiDomesticavel.MODID)
public class ZumbiDomesticavel {
    public static final String MODID = "zumbidomesticavel";
    public static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTIDADES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    /** Engrenagem: troca o modo do zumbi domesticado (Neutro, Hostil, Pacífico). */
    public static final RegistryObject<Item> ENGRENAGEM =
        ITENS.register("engrenagem", () -> new Item(new Item.Properties().stacksTo(1)));

    /** Estrela do General: transforma um zumbi domesticado no Zumbi General. */
    public static final RegistryObject<Item> ESTRELA =
        ITENS.register("estrela_general", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)) {
            @Override
            public boolean isFoil(ItemStack pilha) {
                return true; // brilho de encantado, sem encantamento
            }
        });

    /** O Zumbi General: 4 blocos de altura. */
    public static final RegistryObject<EntityType<ZumbiGeneral>> GENERAL =
        ENTIDADES.register("zumbi_general", () ->
            EntityType.Builder.of(ZumbiGeneral::new, MobCategory.MONSTER)
                .sized(0.8F, 2.5F)
                .clientTrackingRange(10)
                .build("zumbi_general"));

    public ZumbiDomesticavel() {
        IEventBus busDoMod = FMLJavaModLoadingContext.get().getModEventBus();
        ITENS.register(busDoMod);
        ENTIDADES.register(busDoMod);
        busDoMod.addListener(this::adicionarNaAbaCriativa);
        busDoMod.addListener(this::atributos);

        MinecraftForge.EVENT_BUS.register(new ZumbiEventos());
    }

    private void atributos(EntityAttributeCreationEvent ev) {
        ev.put(GENERAL.get(), ZumbiGeneral.atributos().build());
    }

    private void adicionarNaAbaCriativa(BuildCreativeModeTabContentsEvent ev) {
        if (ev.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            ev.accept(ENGRENAGEM);
            ev.accept(ESTRELA);
        }
    }
}
