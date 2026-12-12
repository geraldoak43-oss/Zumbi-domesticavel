package com.carlos.zumbidomesticavel;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * O Zumbi General: um zumbi domesticado gigante (4 blocos de altura),
 * 100 de vida e 8 de dano por golpe (4 corações).
 */
public class ZumbiGeneral extends Zombie {

    public ZumbiGeneral(EntityType<? extends Zombie> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public static AttributeSupplier.Builder atributos() {
        return Zombie.createAttributes()
            .add(Attributes.MAX_HEALTH, 100.0D)
            .add(Attributes.ATTACK_DAMAGE, 8.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensoes) {
        return 3.6F;
    }

    @Override
    public boolean isBaby() {
        return false;
    }
}
