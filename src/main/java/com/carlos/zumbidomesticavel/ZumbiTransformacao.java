package com.carlos.zumbidomesticavel;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * A transformação de um zumbi domesticado em Zumbi General (5 segundos):
 * o zumbi levita girando, uma espiral de fogo de alma sobe em volta dele,
 * raios caem e, no fim, uma explosão de energia revela o General.
 */
public final class ZumbiTransformacao {
    private static final String TEMPO = "zd_transf";
    private static final String BASE_Y = "zd_transf_y";
    private static final int DURACAO = 100;

    private static final DustParticleOptions VERMELHO = new DustParticleOptions(new Vector3f(0.85F, 0.03F, 0.08F), 1.6F);

    private ZumbiTransformacao() {}

    public static boolean emAndamento(Zombie z) {
        return z.getPersistentData().contains(TEMPO);
    }

    public static void iniciar(Zombie z) {
        CompoundTag d = z.getPersistentData();
        d.putInt(TEMPO, DURACAO);
        d.putDouble(BASE_Y, z.getY());
        z.getNavigation().stop();
        z.setTarget(null);
        z.setNoAi(true);
        z.setNoGravity(true);
        z.setInvulnerable(true);
        if (z.level() instanceof ServerLevel nivel) {
            nivel.playSound(null, z.getX(), z.getY(), z.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.2F, 0.6F);
            nivel.playSound(null, z.getX(), z.getY(), z.getZ(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.HOSTILE, 1.5F, 0.5F);
        }
    }

    /** Chamado a cada tick do servidor para zumbis em transformação. */
    public static void tick(Zombie z) {
        if (!(z.level() instanceof ServerLevel nivel)) return;
        CompoundTag d = z.getPersistentData();
        int restante = d.getInt(TEMPO);
        int passou = DURACAO - restante;
        float p = passou / (float) DURACAO;
        double baseY = d.getDouble(BASE_Y);
        double x = z.getX();
        double zz = z.getZ();

        // Levita e gira cada vez mais rápido
        double subida = 2.2D * Math.sin(Math.min(p / 0.85F, 1.0F) * Math.PI / 2.0D);
        z.setPos(x, baseY + subida, zz);
        z.setDeltaMovement(Vec3.ZERO);
        float giro = z.getYRot() + 6.0F + 40.0F * p * p;
        z.setYRot(giro);
        z.setYBodyRot(giro);
        z.setYHeadRot(giro);

        // Espiral de fogo de alma subindo em volta
        for (int i = 0; i < 3; i++) {
            double ang = passou * 0.35D + i * (Math.PI * 2.0D / 3.0D);
            double raio = 0.5D + 1.4D * (1.0F - p);
            double alt = (passou * 0.09D + i * 1.15D) % 3.8D;
            nivel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                x + Math.cos(ang) * raio, baseY + alt, zz + Math.sin(ang) * raio, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        // Energia vermelha em volta do corpo
        nivel.sendParticles(VERMELHO, x, baseY + subida + 1.0D, zz, 3, 0.45D, 0.8D, 0.45D, 0.0D);
        // Sugando energia do chão
        if (passou % 2 == 0) {
            nivel.sendParticles(ParticleTypes.REVERSE_PORTAL, x, baseY + 0.2D, zz, 6, 0.9D, 0.1D, 0.9D, 0.04D);
        }
        // Anel de fogo que vai ficando mais apertado
        if (passou % 10 == 0) {
            double r = 3.5D * (1.0F - p) + 1.0D;
            for (int i = 0; i < 24; i++) {
                double a = i * (Math.PI * 2.0D / 24.0D);
                nivel.sendParticles(ParticleTypes.FLAME, x + Math.cos(a) * r, baseY + 0.1D, zz + Math.sin(a) * r, 1, 0.0D, 0.02D, 0.0D, 0.0D);
            }
        }

        // Sons que vão ficando mais agudos
        if (passou % 20 == 0) {
            nivel.playSound(null, x, baseY, zz, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 1.4F, 0.6F + p * 0.8F);
        }
        // Raios só de efeito (não queimam nem machucam)
        if (passou == 55 || passou == 80) {
            raio(nivel, x, baseY, zz);
        }
        if (passou == 85) {
            nivel.playSound(null, x, baseY, zz, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.0F, 0.55F);
        }

        d.putInt(TEMPO, restante - 1);
        if (restante <= 1) {
            finalizar(z, nivel, x, baseY, zz);
        }
    }

    private static void raio(ServerLevel nivel, double x, double y, double z) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(nivel);
        if (bolt != null) {
            bolt.moveTo(Vec3.atBottomCenterOf(BlockPos.containing(x, y, z)));
            bolt.setVisualOnly(true);
            nivel.addFreshEntity(bolt);
        }
    }

    private static void finalizar(Zombie z, ServerLevel nivel, double x, double baseY, double zz) {
        UUID dono = ZumbiDados.dono(z);
        ZumbiGeneral g = ZumbiDomesticavel.GENERAL.get().create(nivel);
        if (g == null || dono == null) {
            // Algo deu errado: solta o zumbi como estava
            z.getPersistentData().remove(TEMPO);
            z.setNoAi(false);
            z.setNoGravity(false);
            z.setInvulnerable(false);
            return;
        }

        g.moveTo(x, baseY, zz, z.getYRot(), 0.0F);
        ZumbiDados.setDono(g, dono);
        ZumbiDados.setModo(g, ZumbiDados.modo(z));
        ZumbiDados.setSentado(g, false);
        if (z.hasCustomName()) {
            g.setCustomName(z.getCustomName());
            g.setCustomNameVisible(z.isCustomNameVisible());
        }

        // Passa o equipamento, menos o capacete (o General tem o dele)
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack peca = z.getItemBySlot(slot);
            if (peca.isEmpty()) continue;
            if (slot == EquipmentSlot.HEAD) {
                z.spawnAtLocation(peca.copy());
            } else {
                g.setItemSlot(slot, peca.copy());
                g.setDropChance(slot, 2.0F);
            }
        }
        ItemStack capacete = new ItemStack(Items.GOLDEN_HELMET);
        capacete.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 3);
        capacete.getOrCreateTag().putBoolean("Unbreakable", true); // o sol não quebra o capacete
        g.setItemSlot(EquipmentSlot.HEAD, capacete);
        g.setDropChance(EquipmentSlot.HEAD, 0.0F);

        g.setHealth(g.getMaxHealth());
        g.setPersistenceRequired();
        g.setCanPickUpLoot(false);

        ZumbiContorno.remover(z);
        z.discard();
        nivel.addFreshEntity(g);

        // Explosão final
        nivel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, baseY + 1.0D, zz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        nivel.sendParticles(ParticleTypes.LARGE_SMOKE, x, baseY + 1.0D, zz, 40, 0.8D, 1.2D, 0.8D, 0.05D);
        for (int i = 0; i < 48; i++) {
            double a = i * (Math.PI * 2.0D / 48.0D);
            nivel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, baseY + 0.2D, zz, 0, Math.cos(a), 0.05D, Math.sin(a), 0.45D);
            nivel.sendParticles(ParticleTypes.FLAME, x, baseY + 0.2D, zz, 0, Math.cos(a), 0.08D, Math.sin(a), 0.25D);
        }
        raio(nivel, x, baseY, zz);
        nivel.playSound(null, x, baseY, zz, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.3F);
        nivel.playSound(null, x, baseY, zz, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 0.7F);

        Player jogador = nivel.getPlayerByUUID(dono);
        if (jogador != null) {
            jogador.displayClientMessage(Component.literal("§4§lO General se ergueu!"), true);
        }
    }
}
