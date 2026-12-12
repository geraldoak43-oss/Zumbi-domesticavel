package com.carlos.zumbidomesticavel;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * O Zumbi General: um zumbi domesticado gigante (2,5 blocos de altura),
 * 500 de vida e 6 de dano por golpe (3 corações).
 */
public class ZumbiGeneral extends Zombie {

    public ZumbiGeneral(EntityType<? extends Zombie> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public static AttributeSupplier.Builder atributos() {
        return Zombie.createAttributes()
            .add(Attributes.MAX_HEALTH, 500.0D)
            .add(Attributes.ATTACK_DAMAGE, 6.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensoes) {
        return 2.3F;
    }

    @Override
    public boolean isBaby() {
        return false;
    }
}
