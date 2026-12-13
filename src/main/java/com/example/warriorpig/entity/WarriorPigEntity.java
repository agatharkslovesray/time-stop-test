package com.example.warriorpig.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class WarriorPigEntity extends Monster {
    private static final EntityDataAccessor<Integer> DRAW_TICKS =
            SynchedEntityData.defineId(WarriorPigEntity.class, EntityDataSerializers.INT);

    public static final int MAX_DRAW_TICKS = 22;
    private int prevDrawTicks = 0;

    public WarriorPigEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.25F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DRAW_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true) {
            @Override
            public boolean canUse() {
                return isSwordDrawn() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return isSwordDrawn() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public void startDrawAnimation() {
        this.entityData.set(DRAW_TICKS, 1);
        this.prevDrawTicks = 0;
        this.playSound(SoundEvents.PIG_HURT, 1.0F, 0.7F);
    }

    public boolean isSwordDrawn() {
        return this.entityData.get(DRAW_TICKS) >= MAX_DRAW_TICKS;
    }

    public float getDrawProgress(float partialTick) {
        int current = this.entityData.get(DRAW_TICKS);
        if (current == 0) return 1.0F;
        float interpolated = Mth.lerp(partialTick, this.prevDrawTicks, current);
        return Mth.clamp(interpolated / (float) MAX_DRAW_TICKS, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        int ticks = this.entityData.get(DRAW_TICKS);
        this.prevDrawTicks = ticks;

        if (ticks > 0 && ticks < MAX_DRAW_TICKS) {
            this.getNavigation().stop();
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);

            int nextTick = ticks + 1;
            this.entityData.set(DRAW_TICKS, nextTick);

            if (nextTick == 11 && !this.level().isClientSide) {
                this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                this.playSound(SoundEvents.ARMOR_EQUIP_IRON, 1.2F, 1.15F);
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.3F);
            }
        }
    }
}
