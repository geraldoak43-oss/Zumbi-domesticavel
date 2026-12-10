package com.carlos.zumbidomesticavel.ia;

import com.carlos.zumbidomesticavel.ZumbiDados;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Zombie;

/** Revida quem bater nele, menos o dono (e os pets/zumbis do dono). */
public class RevidarGoal extends HurtByTargetGoal {
    private final Zombie zumbi;

    public RevidarGoal(Zombie zumbi) {
        super(zumbi);
        this.zumbi = zumbi;
    }

    @Override
    public boolean canUse() {
        if (ZumbiDados.sentado(zumbi) || ZumbiDados.pacifico(zumbi)) return false;
        LivingEntity atacante = zumbi.getLastHurtByMob();
        if (atacante != null && !ZumbiDados.podeAtacar(zumbi, atacante)) return false;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (ZumbiDados.sentado(zumbi) || ZumbiDados.pacifico(zumbi)) return false;
        return super.canContinueToUse();
    }
}
