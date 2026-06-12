package com.crispywafer.crispywaferguntracker;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = CrispyWaferGunTrackerMod.MODID, value = Dist.CLIENT)
public class AimHandler {

    // 持续瞄准模式（Alt 切换）
    private static boolean isContinuousAimActive = false;

    // 甩枪模式（侧键5 按住）
    private static boolean isFlicking = false;
    private static float originalYaw;
    private static float originalPitch;
    private static boolean hasRecordedOriginal = false;

    // 归位状态
    private static boolean isReturning = false;
    private static float returnStartYaw;
    private static float returnStartPitch;
    private static float returnTargetYaw;
    private static float returnTargetPitch;
    private static double returnProgress = 0.0;

    // 子步配置（每 tick 分解为多少步，越大越平滑）
    public static int AIM_SUBSTEPS = 4;

    // 配置速度值
    public static double CONTINUOUS_SMOOTH_SPEED = 0.65;
    public static double FLICK_SPEED = 0.95;
    public static double FLICK_RETURN_SPEED = 0.95;

    @Nullable
    private static LivingEntity currentTarget = null;
    @Nullable
    private static Vec3 currentTargetPos = null;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // 持续瞄准模式（子步平滑）
        if (isContinuousAimActive && !isFlicking && !isReturning) {
            // 每帧更新目标
            TargetSelector.INSTANCE.selectTarget(mc.player);
            currentTarget = TargetSelector.INSTANCE.getTarget();
            currentTargetPos = TargetSelector.INSTANCE.getTargetHeadPos();

            if (currentTarget != null && currentTargetPos != null) {
                Vec2 neededAngle = calculateNeededAngle(mc.player, currentTargetPos);
                if (neededAngle != null) {
                    float targetYaw = neededAngle.x;
                    float targetPitch = neededAngle.y;

                    // 当前角度
                    float currentYaw = mc.player.getYRot();
                    float currentPitch = mc.player.getXRot();

                    // 计算差值
                    float deltaYaw = targetYaw - currentYaw;
                    float deltaPitch = targetPitch - currentPitch;
                    // 规范化 Yaw 差值到 [-180, 180]
                    while (deltaYaw > 180) deltaYaw -= 360;
                    while (deltaYaw < -180) deltaYaw += 360;

                    // 应用平滑速度得到本 tick 最终目标角度
                    float finalYaw = currentYaw + deltaYaw * (float) CONTINUOUS_SMOOTH_SPEED;
                    float finalPitch = currentPitch + deltaPitch * (float) CONTINUOUS_SMOOTH_SPEED;

                    // 计算每子步的移动量
                    float stepYaw = (finalYaw - currentYaw) / AIM_SUBSTEPS;
                    float stepPitch = (finalPitch - currentPitch) / AIM_SUBSTEPS;

                    // 执行子步移动
                    for (int i = 0; i < AIM_SUBSTEPS; i++) {
                        currentYaw += stepYaw;
                        currentPitch += stepPitch;
                        mc.player.setYRot(currentYaw);
                        mc.player.setXRot(currentPitch);
                    }
                }
            }
        }

        // 甩枪模式（按住侧键5）
        boolean flickDown = Keybindings.flickKey.isDown();

        if (flickDown && !isFlicking && !isReturning) {
            isFlicking = true;
            hasRecordedOriginal = false;
            isReturning = false;
        }

        if (isFlicking) {
            if (!hasRecordedOriginal) {
                originalYaw = mc.player.getYRot();
                originalPitch = mc.player.getXRot();
                hasRecordedOriginal = true;
            }

            TargetSelector.INSTANCE.selectTarget(mc.player);
            currentTarget = TargetSelector.INSTANCE.getTarget();
            currentTargetPos = TargetSelector.INSTANCE.getTargetHeadPos();

            if (currentTarget != null && currentTargetPos != null) {
                Vec2 neededAngle = calculateNeededAngle(mc.player, currentTargetPos);
                if (neededAngle != null) {
                    float targetYaw = neededAngle.x;
                    float targetPitch = neededAngle.y;

                    if (FLICK_SPEED >= 1.0) {
                        mc.player.setYRot(targetYaw);
                        mc.player.setXRot(targetPitch);
                    } else {
                        float newYaw = (float) (mc.player.getYRot() + (targetYaw - mc.player.getYRot()) * FLICK_SPEED);
                        float newPitch = (float) (mc.player.getXRot() + (targetPitch - mc.player.getXRot()) * FLICK_SPEED);
                        mc.player.setYRot(newYaw);
                        mc.player.setXRot(newPitch);
                    }
                }
            }
        }

        // 松开侧键5 -> 归位
        if (!flickDown && isFlicking) {
            returnStartYaw = mc.player.getYRot();
            returnStartPitch = mc.player.getXRot();
            returnTargetYaw = originalYaw;
            returnTargetPitch = originalPitch;
            returnProgress = 0.0;
            isReturning = true;
            isFlicking = false;
            hasRecordedOriginal = false;
        }

        // 归位过程（子步平滑同样适用，但归位本身速度可调，不增加子步复杂度）
        if (isReturning) {
            if (returnProgress >= 1.0) {
                mc.player.setYRot(returnTargetYaw);
                mc.player.setXRot(returnTargetPitch);
                isReturning = false;
                if (isContinuousAimActive) {
                    TargetSelector.INSTANCE.selectTarget(mc.player);
                    currentTarget = TargetSelector.INSTANCE.getTarget();
                    currentTargetPos = TargetSelector.INSTANCE.getTargetHeadPos();
                } else {
                    TargetSelector.INSTANCE.clearTarget();
                    currentTarget = null;
                    currentTargetPos = null;
                }
            } else {
                returnProgress += FLICK_RETURN_SPEED;
                if (returnProgress > 1.0) returnProgress = 1.0;
                float newYaw = (float) (returnStartYaw + (returnTargetYaw - returnStartYaw) * returnProgress);
                float newPitch = (float) (returnStartPitch + (returnTargetPitch - returnStartPitch) * returnProgress);
                mc.player.setYRot(newYaw);
                mc.player.setXRot(newPitch);
            }
        }

        // Alt 切换持续瞄准模式
        if (Keybindings.toggleAimKey.consumeClick()) {
            isContinuousAimActive = !isContinuousAimActive;
            if (!isContinuousAimActive) {
                if (!isFlicking && !isReturning) {
                    TargetSelector.INSTANCE.clearTarget();
                    currentTarget = null;
                    currentTargetPos = null;
                }
            } else {
                if (!isFlicking && !isReturning) {
                    TargetSelector.INSTANCE.selectTarget(mc.player);
                    currentTarget = TargetSelector.INSTANCE.getTarget();
                    currentTargetPos = TargetSelector.INSTANCE.getTargetHeadPos();
                }
            }
        }
    }

    @Nullable
    private static Vec2 calculateNeededAngle(LocalPlayer player, Vec3 targetPos) {
        Vec3 eyePos = player.getEyePosition();
        double dx = targetPos.x - eyePos.x;
        double dy = targetPos.y - eyePos.y;
        double dz = targetPos.z - eyePos.z;

        double distanceXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, distanceXZ));
        return new Vec2(yaw, pitch);
    }
}