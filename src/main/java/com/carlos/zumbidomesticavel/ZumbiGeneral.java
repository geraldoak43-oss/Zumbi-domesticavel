package com.carlos.zumbidomesticavel;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * O Zumbi General: um zumbi domesticado grande (2,5 blocos de altura),
 * 500 de vida e 6 de dano por golpe (3 corações). Modelo 3D feito com GeckoLib.
 */
public class ZumbiGeneral extends Zombie implements GeoEntity {
    private static final RawAnimation PARADO = RawAnimation.begin().thenLoop("animation.zumbi_general.parado");
    private static final RawAnimation ANDAR = RawAnimation.begin().thenLoop("animation.zumbi_general.andar");
    private static final RawAnimation ATACAR = RawAnimation.begin().then("animation.zumbi_general.atacar", Animation.LoopType.PLAY_ONCE);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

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

    // ---------------- Animações (GeckoLib) ----------------
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controladores) {
        controladores.add(new AnimationController<>(this, "movimento", 5, this::movimento));
        controladores.add(new AnimationController<>(this, "ataque", 0, this::ataque));
    }

    private PlayState movimento(AnimationState<ZumbiGeneral> estado) {
        estado.getController().setAnimation(estado.isMoving() ? ANDAR : PARADO);
        return PlayState.CONTINUE;
    }

    private PlayState ataque(AnimationState<ZumbiGeneral> estado) {
        if (this.swinging && estado.getController().getAnimationState() == AnimationController.State.STOPPED) {
            estado.getController().forceAnimationReset();
            estado.getController().setAnimation(ATACAR);
            this.swinging = false;
        }
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
