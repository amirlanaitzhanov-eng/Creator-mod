package com.creatorhorror.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public class CreatorEntity extends PathAwareEntity {
    // 1 = statue-like idle, 2 = active chase, 3 = short jumpscare animation
    private int stage = 1;
    private int jumpscareTicks = 0;

    public CreatorEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 12;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 80.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.7);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.35, true));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.65));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));
        this.targetSelector.add(1, new net.minecraft.entity.ai.goal.ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        if (stage == 1) {
            this.getNavigation().stop();
            this.setVelocity(0, this.getVelocity().y, 0);
            this.setTarget(null);
        }
        if (jumpscareTicks > 0) {
            jumpscareTicks--;
            if (jumpscareTicks == 0 && stage == 3) stage = 2;
        }
    }

    public int getStage() { return stage; }

    public void setStage(int value) {
        this.stage = Math.max(1, Math.min(2, value));
        this.jumpscareTicks = 0;
        if (stage == 1) {
            this.getNavigation().stop();
            this.setTarget(null);
        }
    }

    public void triggerJumpscare() {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            this.stage = 3;
            this.jumpscareTicks = 35;
            serverWorld.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_WARDEN_ROAR,
                    SoundCategory.HOSTILE, 1.8f, 0.75f);
            this.setTarget(serverWorld.getClosestPlayer(this, 24.0));
        }
    }

    public boolean isJumpscaring() { return jumpscareTicks > 0; }

    @Override
    public boolean canTarget(LivingEntity target) {
        return stage != 1 && super.canTarget(target);
    }

    @Override
    protected net.minecraft.sound.SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SPIDER_AMBIENT;
    }

    @Override
    protected net.minecraft.sound.SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource source) {
        return SoundEvents.ENTITY_SPIDER_HURT;
    }

    @Override
    protected net.minecraft.sound.SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SPIDER_DEATH;
    }
}
