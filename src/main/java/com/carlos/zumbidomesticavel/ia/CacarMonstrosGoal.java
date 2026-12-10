package com.carlos.zumbidomesticavel.ia;

import com.carlos.zumbidomesticavel.ZumbiDados;

import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;

/**
 * Modo Hostil: ataca sozinho monstros num raio de 16 blocos.
 * Ficam de fora: endermans e piglins zumbis (chamam o bando todo), creepers (explodem)
 * e os outros zumbis domesticados.
 */
public class CacarMonstrosGoal extends NearestAttackableTargetGoal<Monster> {
    private static final double RAIO = 16.0D;
    private final Zombie zumbi;

    public CacarMonstrosGoal(Zombie zumbi) {
        super(zumbi, Monster.class, 10, true, false, alvo ->
            !(alvo instanceof EnderMan)
                && !(alvo instanceof ZombifiedPiglin)
                && !ZumbiDados.domesticado(alvo)
                && ZumbiDados.podeAtacar(zumbi, alvo)
                && alvo.distanceToSqr(zumbi) < RAIO * RAIO);
        this.zumbi = zumbi;
    }

    private boolean ativo() {
        return ZumbiDados.modo(zumbi) == ZumbiDados.Modo.HOSTIL && !ZumbiDados.sentado(zumbi);
    }

    @Override
    public boolean canUse() {
        return ativo() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return ativo() && super.canContinueToUse();
    }
}
