package com.carlos.zumbidomesticavel;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.carlos.zumbidomesticavel.ia.CacarMonstrosGoal;
import com.carlos.zumbidomesticavel.ia.DefenderDonoGoal;
import com.carlos.zumbidomesticavel.ia.RevidarGoal;
import com.carlos.zumbidomesticavel.ia.SeguirDonoGoal;
import com.carlos.zumbidomesticavel.ia.SentarGoal;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ZumbiEventos {

    private static final UUID VELOCIDADE_ATAQUE_ID = UUID.fromString("5b0c1c1e-3f7a-4c58-9d3e-2a6b7c8d9e01");
    private static final double VIDA = 30.0D;
    private static final double DANO = 4.0D;
    private static final EquipmentSlot[] ARMADURA = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
    };

    // ------------------------------------------------------------------
    // Clique com o botão direito no zumbi
    // ------------------------------------------------------------------
    @SubscribeEvent
    public void aoInteragir(PlayerInteractEvent.EntityInteract ev) {
        if (ev.getHand() != InteractionHand.MAIN_HAND) return;
        if (!ZumbiDados.ehZumbiComum(ev.getTarget())) return;

        Zombie zumbi = (Zombie) ev.getTarget();
        Player jogador = ev.getEntity();
        ItemStack item = ev.getItemStack();

        if (ev.getLevel().isClientSide()) {
            // No lado do jogador: impede comer a carne / vestir a armadura / usar o item da mão.
            // O zumbi domesticado brilha, então dá pra reconhecer ele aqui pelo contorno.
            if (itemRelevante(item) || zumbi.isCurrentlyGlowing()) {
                ev.setCanceled(true);
                ev.setCancellationResult(InteractionResult.SUCCESS);
            }
            return;
        }

        InteractionResult resultado = tratarClique(zumbi, jogador, item);
        if (resultado != InteractionResult.PASS || itemRelevante(item)) {
            ev.setCanceled(true);
            ev.setCancellationResult(resultado == InteractionResult.PASS ? InteractionResult.SUCCESS : resultado);
        }
    }

    private static boolean ehCarneCrua(ItemStack item) {
        return item.is(Items.PORKCHOP) || item.is(Items.BEEF) || item.is(Items.CHICKEN);
    }

    private static boolean ehCarne(ItemStack item) {
        // Qualquer carne (porco, vaca, galinha, carneiro, coelho, bacalhau não, carne podre...)
        var comida = item.getItem().getFoodProperties();
        return comida != null && comida.isMeat();
    }

    private static boolean ehEngrenagem(ItemStack item) {
        return item.is(ZumbiDomesticavel.ENGRENAGEM.get());
    }

    private static boolean itemRelevante(ItemStack item) {
        return ehCarne(item) || ehCarneCrua(item) || ehEngrenagem(item) || item.is(Items.BEDROCK)
            || item.is(ZumbiDomesticavel.ESTRELA.get())
            || item.getItem() instanceof ArmorItem || item.getItem() instanceof SwordItem;
    }

    private InteractionResult tratarClique(Zombie zumbi, Player jogador, ItemStack item) {
        // Zumbi selvagem: só a carne de porco crua faz algo
        if (!ZumbiDados.domesticado(zumbi)) {
            boolean especial = item.is(Items.BEDROCK);
            if (!ehCarneCrua(item) && !especial) return InteractionResult.PASS;
            gastar(jogador, item);
            if (especial || zumbi.getRandom().nextInt(3) == 0) {
                domesticar(zumbi, jogador);
                if (especial) equiparEspecial(zumbi);
            } else {
                particulas(zumbi, ParticleTypes.SMOKE, 7);
            }
            return InteractionResult.SUCCESS;
        }

        // Zumbi de outra pessoa: não faz nada
        if (!ZumbiDados.ehDono(zumbi, jogador)) return InteractionResult.PASS;

        // Durante a transformação ele não responde a nada
        if (ZumbiTransformacao.emAndamento(zumbi)) return InteractionResult.SUCCESS;

        // Estrela do General: transforma o zumbi no Zumbi General
        if (item.is(ZumbiDomesticavel.ESTRELA.get())) {
            if (zumbi instanceof ZumbiGeneral) {
                jogador.displayClientMessage(Component.literal("§cEle já é um General!"), true);
            } else if (zumbi.isBaby()) {
                jogador.displayClientMessage(Component.literal("§cSó um zumbi adulto pode virar General."), true);
            } else {
                gastar(jogador, item);
                ZumbiTransformacao.iniciar(zumbi);
            }
            return InteractionResult.SUCCESS;
        }

        // Engrenagem: troca o modo (Neutro -> Hostil -> Pacífico -> Neutro)
        if (ehEngrenagem(item)) {
            ZumbiDados.Modo novo = ZumbiDados.proximoModo(ZumbiDados.modo(zumbi));
            ZumbiDados.setModo(zumbi, novo);
            ZumbiContorno.aplicar(zumbi);
            if (novo == ZumbiDados.Modo.PACIFICO) zumbi.setTarget(null);
            String texto = switch (novo) {
                case NEUTRO -> "§eModo: Neutro";
                case HOSTIL -> "§cModo: Hostil";
                case PACIFICO -> "§aModo: Pacífico";
            };
            jogador.displayClientMessage(Component.literal(texto), true);
            zumbi.playSound(SoundEvents.STONE_BUTTON_CLICK_ON, 0.6F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        // Curar
        if (ehCarne(item)) {
            if (zumbi.getHealth() < zumbi.getMaxHealth()) {
                var comida = item.getItem().getFoodProperties();
                float cura = Math.max(4.0F, comida == null ? 4.0F : comida.getNutrition());
                zumbi.heal(cura);
                gastar(jogador, item);
                particulas(zumbi, ParticleTypes.HEART, 3);
            }
            return InteractionResult.SUCCESS;
        }

        // Armadura
        if (item.getItem() instanceof ArmorItem armadura) {
            trocarEquipamento(zumbi, jogador, item, armadura.getEquipmentSlot());
            return InteractionResult.SUCCESS;
        }

        // Espada
        if (item.getItem() instanceof SwordItem) {
            trocarEquipamento(zumbi, jogador, item, EquipmentSlot.MAINHAND);
            return InteractionResult.SUCCESS;
        }

        // Agachado + mão vazia: tira as armaduras
        if (item.isEmpty() && jogador.isShiftKeyDown()) {
            tirarArmaduras(zumbi);
            return InteractionResult.SUCCESS;
        }

        // Qualquer outra coisa (mão vazia, bloco ou item comum): Ficar / Seguir
        boolean ficar = !ZumbiDados.sentado(zumbi);
        ZumbiDados.setSentado(zumbi, ficar);
        if (ficar) {
            zumbi.getNavigation().stop();
            zumbi.setTarget(null);
        }
        jogador.displayClientMessage(Component.literal(ficar ? "§eZumbi: Ficar" : "§aZumbi: Seguir"), true);
        return InteractionResult.SUCCESS;
    }

    private void domesticar(Zombie zumbi, Player jogador) {
        ZumbiDados.setDono(zumbi, jogador.getUUID());
        ZumbiDados.setSentado(zumbi, false);

        definirAtributo(zumbi.getAttribute(Attributes.MAX_HEALTH), VIDA);
        definirAtributo(zumbi.getAttribute(Attributes.ATTACK_DAMAGE), DANO);
        definirAtributo(zumbi.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE), 0.0D);
        zumbi.setHealth(zumbi.getMaxHealth());

        zumbi.setTarget(null);
        aplicarIA(zumbi);

        particulas(zumbi, ParticleTypes.HEART, 7);
        jogador.displayClientMessage(Component.literal("§aZumbi domesticado!"), true);
    }

    private static ItemStack encantado(Item base, Object... pares) {
        ItemStack pilha = new ItemStack(base);
        CompoundTag tag = pilha.getOrCreateTag();
        tag.putBoolean("Unbreakable", true);
        ListTag lista = new ListTag();
        for (int i = 0; i < pares.length; i += 2) {
            CompoundTag e = new CompoundTag();
            e.putString("id", "minecraft:" + pares[i]);
            e.putShort("lvl", ((Integer) pares[i + 1]).shortValue());
            lista.add(e);
        }
        tag.put("Enchantments", lista);
        return pilha;
    }

    private static void equiparEspecial(Zombie zumbi) {
        zumbi.setItemSlot(EquipmentSlot.HEAD, encantado(Items.NETHERITE_HELMET,
            "protection", 999, "respiration", 999, "aqua_affinity", 999, "unbreaking", 999, "mending", 999));
        zumbi.setItemSlot(EquipmentSlot.CHEST, encantado(Items.NETHERITE_CHESTPLATE,
            "protection", 999, "unbreaking", 999, "mending", 999));
        zumbi.setItemSlot(EquipmentSlot.LEGS, encantado(Items.NETHERITE_LEGGINGS,
            "protection", 999, "swift_sneak", 999, "unbreaking", 999, "mending", 999));
        zumbi.setItemSlot(EquipmentSlot.FEET, encantado(Items.NETHERITE_BOOTS,
            "protection", 999, "feather_falling", 999, "frost_walker", 999, "depth_strider", 999,
            "soul_speed", 999, "unbreaking", 999, "mending", 999));
        zumbi.setItemSlot(EquipmentSlot.MAINHAND, encantado(Items.NETHERITE_SWORD,
            "sharpness", 999, "smite", 999, "bane_of_arthropods", 999, "fire_aspect", 999, "looting", 10,
            "sweeping", 999, "knockback", 999, "unbreaking", 999, "mending", 999));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot != EquipmentSlot.OFFHAND) zumbi.setDropChance(slot, 0.0F);
        }
    }

    private static void definirAtributo(AttributeInstance atributo, double valor) {
        if (atributo != null) atributo.setBaseValue(valor);
    }

    private void trocarEquipamento(Zombie zumbi, Player jogador, ItemStack item, EquipmentSlot slot) {
        ItemStack antigo = zumbi.getItemBySlot(slot);
        if (!antigo.isEmpty()) {
            zumbi.spawnAtLocation(antigo.copy());
        }
        ItemStack novo = item.copy();
        novo.setCount(1);
        zumbi.setItemSlot(slot, novo);
        zumbi.setDropChance(slot, 2.0F); // sempre dropa quando ele morrer
        gastar(jogador, item);
        zumbi.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
    }

    private void tirarArmaduras(Zombie zumbi) {
        boolean tirouAlgo = false;
        for (EquipmentSlot slot : ARMADURA) {
            ItemStack peca = zumbi.getItemBySlot(slot);
            if (!peca.isEmpty()) {
                zumbi.spawnAtLocation(peca.copy());
                zumbi.setItemSlot(slot, ItemStack.EMPTY);
                tirouAlgo = true;
            }
        }
        if (tirouAlgo) zumbi.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 0.8F);
    }

    private static void gastar(Player jogador, ItemStack item) {
        if (!jogador.getAbilities().instabuild) item.shrink(1);
    }

    private static void particulas(Zombie zumbi, ParticleOptions tipo, int quantidade) {
        if (zumbi.level() instanceof ServerLevel nivel) {
            nivel.sendParticles(tipo, zumbi.getX(), zumbi.getY() + zumbi.getBbHeight() * 0.8D, zumbi.getZ(),
                quantidade, 0.4D, 0.4D, 0.4D, 0.02D);
        }
    }

    // ------------------------------------------------------------------
    // IA do zumbi domesticado
    // ------------------------------------------------------------------
    private static void aplicarIA(Zombie zumbi) {
        // Tira todos os alvos normais (jogadores, aldeões, golens, tartarugas)
        removerGoals(zumbi.targetSelector.getAvailableGoals(), zumbi, true);
        // Tira "ir pra vila" e "quebrar ovo de tartaruga"
        removerGoals(zumbi.goalSelector.getAvailableGoals(), zumbi, false);

        zumbi.goalSelector.addGoal(1, new SentarGoal(zumbi));
        zumbi.goalSelector.addGoal(3, new SeguirDonoGoal(zumbi, 1.2D, 10.0F, 2.0F));

        zumbi.targetSelector.addGoal(1, new DefenderDonoGoal(zumbi, true));
        zumbi.targetSelector.addGoal(2, new DefenderDonoGoal(zumbi, false));
        zumbi.targetSelector.addGoal(3, new RevidarGoal(zumbi));
        zumbi.targetSelector.addGoal(4, new CacarMonstrosGoal(zumbi));

        zumbi.setPersistenceRequired();
        zumbi.setCanPickUpLoot(false);
        ZumbiContorno.aplicar(zumbi);
    }

    private static void removerGoals(java.util.Set<WrappedGoal> goals, Zombie zumbi, boolean alvos) {
        List<Goal> remover = new ArrayList<>();
        for (WrappedGoal w : goals) {
            Goal g = w.getGoal();
            if (alvos || g instanceof MoveThroughVillageGoal || g instanceof RemoveBlockGoal) {
                remover.add(g);
            }
        }
        for (Goal g : remover) {
            if (alvos) zumbi.targetSelector.removeGoal(g);
            else zumbi.goalSelector.removeGoal(g);
        }
    }

    /** Toda vez que um zumbi domesticado carrega no mundo, a IA dele é refeita. */
    @SubscribeEvent
    public void aoEntrarNoMundo(EntityJoinLevelEvent ev) {
        if (ev.getLevel().isClientSide()) return;
        if (ZumbiDados.ehZumbiComum(ev.getEntity()) && ZumbiDados.domesticado(ev.getEntity())) {
            aplicarIA((Zombie) ev.getEntity());
        }
    }

    private static final int MAX_REVIVER = 2;
    private static final double DISTANCIA_GENERAL = 48.0D;

    /**
     * Quando o zumbi domesticado morre: se houver um General vivo do mesmo dono por perto,
     * ele ressurge (até 2 vezes). Senão, sai do time de cor (limpeza).
     */
    @SubscribeEvent
    public void aoMorrer(LivingDeathEvent ev) {
        if (ev.getEntity().level().isClientSide() || !ZumbiDados.domesticado(ev.getEntity())) return;
        Zombie z = (Zombie) ev.getEntity();

        if (!(z instanceof ZumbiGeneral)
                && !ev.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !ZumbiTransformacao.emAndamento(z)
                && z.getPersistentData().getInt("zd_revivido") < MAX_REVIVER
                && temGeneralPorPerto(z)) {
            int vezes = z.getPersistentData().getInt("zd_revivido") + 1;
            z.getPersistentData().putInt("zd_revivido", vezes);
            ev.setCanceled(true);
            z.setHealth(z.getMaxHealth());
            z.clearFire();
            z.removeAllEffects();
            z.setTarget(null);
            z.level().broadcastEntityEvent(z, (byte) 35); // efeito do totem
            if (z.level() instanceof ServerLevel nivel) {
                nivel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, z.getX(), z.getY() + 1.0D, z.getZ(),
                    30, 0.4D, 0.8D, 0.4D, 0.05D);
            }
            Player dono = ZumbiDados.donoOnline(z);
            if (dono != null) {
                dono.displayClientMessage(Component.literal("§6Um zumbi ressurgiu pelo General! (" + vezes + "/" + MAX_REVIVER + ")"), true);
            }
            return;
        }

        ZumbiContorno.remover(z);
    }

    private static boolean temGeneralPorPerto(Zombie z) {
        UUID dono = ZumbiDados.dono(z);
        if (dono == null) return false;
        List<ZumbiGeneral> generais = z.level().getEntitiesOfClass(ZumbiGeneral.class,
            z.getBoundingBox().inflate(DISTANCIA_GENERAL),
            g -> g.isAlive() && dono.equals(ZumbiDados.dono(g)) && !ZumbiTransformacao.emAndamento(g));
        return !generais.isEmpty();
    }

    /** Roda a animação de transformação dos zumbis que estão virando General. */
    @SubscribeEvent
    public void aoTique(LivingEvent.LivingTickEvent ev) {
        if (ev.getEntity() instanceof Zombie z && !z.level().isClientSide()
                && z.getPersistentData().contains("zd_transf")) {
            ZumbiTransformacao.tick(z);
        }
    }

    /** Zumbi domesticado não vira afogado. */
    @SubscribeEvent
    public void aoConverter(LivingConversionEvent.Pre ev) {
        if (ZumbiDados.domesticado(ev.getEntity())) {
            ev.setCanceled(true);
            ev.setConversionTimer(300);
        }
    }

    /** Golem de ferro e de neve não atacam o zumbi domesticado. */
    @SubscribeEvent
    public void aoMudarAlvo(LivingChangeTargetEvent ev) {
        if ((ev.getEntity() instanceof IronGolem || ev.getEntity() instanceof SnowGolem)
                && ZumbiDados.domesticado(ev.getNewTarget())) {
            ev.setCanceled(true);
        }

        // Domesticado fica 25% mais rápido só enquanto tem um alvo; sem alvo volta ao normal
        if (ev.getEntity() instanceof Zombie z && ZumbiDados.domesticado(z)) {
            AttributeInstance vel = z.getAttribute(Attributes.MOVEMENT_SPEED);
            if (vel != null) {
                vel.removeModifier(VELOCIDADE_ATAQUE_ID);
                if (ev.getNewTarget() != null && !ev.isCanceled()) {
                    vel.addTransientModifier(new AttributeModifier(VELOCIDADE_ATAQUE_ID, "zd_ataque",
                        0.25D, AttributeModifier.Operation.MULTIPLY_BASE));
                }
            }
        }
    }
}
