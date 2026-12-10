package com.carlos.zumbidomesticavel;

import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;

/** Guarda e lê os dados do zumbi domesticado (dono e se está sentado). */
public final class ZumbiDados {
    private static final String DONO = "zd_dono";
    private static final String SENTADO = "zd_sentado";

    private ZumbiDados() {}

    /** Só o zumbi comum (adulto ou bebê). Husk, afogado e zumbi aldeão ficam de fora. */
    public static boolean ehZumbiComum(Entity e) {
        return e instanceof Zombie && e.getType() == EntityType.ZOMBIE;
    }

    @Nullable
    public static UUID dono(Zombie z) {
        CompoundTag t = z.getPersistentData();
        return t.hasUUID(DONO) ? t.getUUID(DONO) : null;
    }

    public static void setDono(Zombie z, UUID dono) {
        z.getPersistentData().putUUID(DONO, dono);
    }

    public static boolean domesticado(Entity e) {
        return e instanceof Zombie z && dono(z) != null;
    }

    public static boolean ehDono(Zombie z, Player p) {
        UUID d = dono(z);
        return d != null && d.equals(p.getUUID());
    }

    public static boolean sentado(Zombie z) {
        return z.getPersistentData().getBoolean(SENTADO);
    }

    public static void setSentado(Zombie z, boolean valor) {
        z.getPersistentData().putBoolean(SENTADO, valor);
    }

    @Nullable
    public static Player donoOnline(Zombie z) {
        UUID d = dono(z);
        return d == null ? null : z.level().getPlayerByUUID(d);
    }

    /** Regras de quem o zumbi domesticado pode atacar. */
    public static boolean podeAtacar(Zombie z, @Nullable LivingEntity alvo) {
        if (alvo == null || !alvo.isAlive() || alvo == z) return false;
        UUID d = dono(z);
        if (d == null) return false;
        if (alvo.getUUID().equals(d)) return false;                 // nunca o dono
        if (alvo instanceof Creeper) return false;                  // evita explosões
        if (alvo instanceof Zombie outro && d.equals(dono(outro))) return false; // outros zumbis do dono
        if (alvo instanceof TamableAnimal pet && d.equals(pet.getOwnerUUID())) return false; // pets do dono
        return true;
    }
}
