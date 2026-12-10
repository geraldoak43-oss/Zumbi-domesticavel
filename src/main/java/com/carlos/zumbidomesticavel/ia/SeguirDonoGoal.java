package com.carlos.zumbidomesticavel.ia;

import java.util.EnumSet;

import com.carlos.zumbidomesticavel.ZumbiDados;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/** Segue o dono como o lobo: anda até ele e se teleporta quando fica longe demais. */
public class SeguirDonoGoal extends Goal {
    private static final double DIST_TELEPORTE = 12.0D;

    private final Zombie zumbi;
    private final double velocidade;
    private final float distInicio;
    private final float distParar;
    private Player dono;
    private int timer;

    public SeguirDonoGoal(Zombie zumbi, double velocidade, float distInicio, float distParar) {
        this.zumbi = zumbi;
        this.velocidade = velocidade;
        this.distInicio = distInicio;
        this.distParar = distParar;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (ZumbiDados.sentado(zumbi)) return false;
        Player p = ZumbiDados.donoOnline(zumbi);
        if (p == null || p.isSpectator()) return false;
        double dist = zumbi.distanceToSqr(p);
        // Se está lutando e o dono não está muito longe, deixa lutar
        if (zumbi.getTarget() != null && zumbi.getTarget().isAlive() && dist < 24 * 24) return false;
        if (dist < distInicio * distInicio) return false;
        this.dono = p;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (dono == null || !dono.isAlive() || ZumbiDados.sentado(zumbi)) return false;
        if (zumbi.getTarget() != null && zumbi.getTarget().isAlive() && zumbi.distanceToSqr(dono) < 24 * 24) return false;
        return zumbi.distanceToSqr(dono) > distParar * distParar;
    }

    @Override
    public void start() {
        this.timer = 0;
    }

    @Override
    public void stop() {
        this.dono = null;
        zumbi.getNavigation().stop();
    }

    @Override
    public void tick() {
        zumbi.getLookControl().setLookAt(dono, 10.0F, (float) zumbi.getMaxHeadXRot());
        if (--timer > 0) return;
        timer = adjustedTickDelay(10);
        if (zumbi.isLeashed() || zumbi.isPassenger()) return;

        if (zumbi.distanceToSqr(dono) >= DIST_TELEPORTE * DIST_TELEPORTE) {
            teleportar();
        } else {
            zumbi.getNavigation().moveTo(dono, velocidade);
        }
    }

    private void teleportar() {
        BlockPos base = dono.blockPosition();
        for (int i = 0; i < 10; i++) {
            int dx = zumbi.getRandom().nextInt(7) - 3;
            int dy = zumbi.getRandom().nextInt(3) - 1;
            int dz = zumbi.getRandom().nextInt(7) - 3;
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;
            BlockPos pos = base.offset(dx, dy, dz);
            if (lugarSeguro(pos)) {
                zumbi.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, zumbi.getYRot(), zumbi.getXRot());
                zumbi.getNavigation().stop();
                return;
            }
        }
    }

    private boolean lugarSeguro(BlockPos pos) {
        BlockPathTypes tipo = WalkNodeEvaluator.getBlockPathTypeStatic(zumbi.level(), pos.mutable());
        if (tipo != BlockPathTypes.WALKABLE) return false;
        BlockPos delta = pos.subtract(zumbi.blockPosition());
        return zumbi.level().noCollision(zumbi, zumbi.getBoundingBox().move(delta));
    }
}
