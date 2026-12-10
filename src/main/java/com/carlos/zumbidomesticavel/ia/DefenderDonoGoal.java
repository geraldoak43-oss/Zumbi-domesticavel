package com.carlos.zumbidomesticavel.ia;

import java.util.EnumSet;

import com.carlos.zumbidomesticavel.ZumbiDados;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;

/**
 * Dois modos, igual ao lobo:
 *  - quemBateuNoDono = true: ataca quem machucou o dono
 *  - quemBateuNoDono = false: ataca quem o dono atacou
 */
public class DefenderDonoGoal extends TargetGoal {
    private final Zombie zumbi;
    private final boolean quemBateuNoDono;
    private LivingEntity alvo;
    private int ultimoTimestamp;

    public DefenderDonoGoal(Zombie zumbi, boolean quemBateuNoDono) {
        super(zumbi, false);
        this.zumbi = zumbi;
        this.quemBateuNoDono = quemBateuNoDono;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (ZumbiDados.sentado(zumbi) || ZumbiDados.pacifico(zumbi)) return false;
        Player dono = ZumbiDados.donoOnline(zumbi);
        if (dono == null) return false;
        if (quemBateuNoDono) {
            alvo = dono.getLastHurtByMob();
            int ts = dono.getLastHurtByMobTimestamp();
            if (ts == ultimoTimestamp) return false;
        } else {
            alvo = dono.getLastHurtMob();
            int ts = dono.getLastHurtMobTimestamp();
            if (ts == ultimoTimestamp) return false;
        }
        return ZumbiDados.podeAtacar(zumbi, alvo) && canAttack(alvo, TargetingConditions.DEFAULT);
    }

    @Override
    public boolean canContinueToUse() {
        if (ZumbiDados.sentado(zumbi) || ZumbiDados.pacifico(zumbi)) return false;
        return super.canContinueToUse();
    }

    @Override
    public void start() {
        zumbi.setTarget(alvo);
        Player dono = ZumbiDados.donoOnline(zumbi);
        if (dono != null) {
            ultimoTimestamp = quemBateuNoDono ? dono.getLastHurtByMobTimestamp() : dono.getLastHurtMobTimestamp();
        }
        super.start();
    }
}
