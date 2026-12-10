package com.carlos.zumbidomesticavel.ia;

import java.util.EnumSet;

import com.carlos.zumbidomesticavel.ZumbiDados;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;

/** Enquanto estiver "sentado", o zumbi fica parado no lugar. */
public class SentarGoal extends Goal {
    private final Zombie zumbi;

    public SentarGoal(Zombie zumbi) {
        this.zumbi = zumbi;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return ZumbiDados.sentado(zumbi) && !zumbi.isInWaterOrBubble();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        zumbi.getNavigation().stop();
        zumbi.setTarget(null);
    }

    @Override
    public void tick() {
        zumbi.getNavigation().stop();
    }
}
