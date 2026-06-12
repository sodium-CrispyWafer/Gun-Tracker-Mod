package com.crispywafer.crispywaferguntracker;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.List;

@Mod.EventBusSubscriber(modid = CrispyWaferGunTrackerMod.MODID, value = Dist.CLIENT)
public class TargetSelector {

    public static TargetSelector INSTANCE = new TargetSelector();

    @Nullable
    private LivingEntity target = null;
    private Vec3 targetHeadPos = null;
    private int targetId = -1;

    /**
     * 选择锁定的目标：玩家（排除自己）或所有敌对生物（Monster），取距离最近的一个
     */
    public void selectTarget(Player player) {
        if (player == null) return;

        List<? extends LivingEntity> entities = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(64.0));

        LivingEntity closest = null;
        double closestDistanceSq = Double.MAX_VALUE;

        for (LivingEntity entity : entities) {
            boolean isTarget = false;
            if (entity instanceof Player && entity != player) {
                isTarget = true;
            } else if (entity instanceof Monster) {
                isTarget = true;
            }

            if (!isTarget) continue;

            double distanceSq = player.distanceToSqr(entity);
            if (distanceSq < closestDistanceSq) {
                closestDistanceSq = distanceSq;
                closest = entity;
            }
        }

        if (closest != null) {
            setTarget(closest, calculateHeadPosition(closest));
        } else {
            clearTarget();
        }
    }

    private Vec3 calculateHeadPosition(LivingEntity entity) {
        double offset = 0.0; // 瞄准头部中心的偏移量
        return entity.getEyePosition().add(0, offset, 0);
    }

    public void setTarget(LivingEntity target, Vec3 headPos) {
        this.target = target;
        this.targetHeadPos = headPos;
        if (target != null) this.targetId = target.getId();
        else this.targetId = -1;
    }

    public void clearTarget() {
        this.target = null;
        this.targetHeadPos = null;
        this.targetId = -1;
    }

    @Nullable
    public LivingEntity getTarget() { return target; }
    public Vec3 getTargetHeadPos() { return targetHeadPos; }
    public int getTargetId() { return targetId; }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (INSTANCE.getTarget() != null) {
            Vec3 newHeadPos = INSTANCE.calculateHeadPosition(INSTANCE.getTarget());
            INSTANCE.targetHeadPos = newHeadPos;
        } else {
            INSTANCE.targetHeadPos = null;
        }
    }
}