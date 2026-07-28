package me.andrew.gravitychanger.client;

import me.andrew.gravitychanger.util.QuaternionUtil;
import me.andrew.gravitychanger.util.RotationUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Quaternion;

@Environment(EnvType.CLIENT)
public class CameraAnimationManager {
    private static final int ANIMATION_DURATION_TICKS = 12;

    private static Direction targetDirection = Direction.DOWN;

    private static Quaternion startQuaternion = Quaternion.IDENTITY.copy();
    private static Quaternion targetQuaternion = Quaternion.IDENTITY.copy();

    private static long animStartTimeMs = 0;
    private static boolean isAnimating = false;

    public static void onGravityChanged(Direction prevGravity, Direction newGravity) {
        if (prevGravity == newGravity) return;

        long now = System.currentTimeMillis();

        if (isAnimating) {
            startQuaternion = getCurrentQuaternion(0.0f);
        } else {
            startQuaternion = RotationUtil.getWorldRotationQuaternion(prevGravity).copy();
        }

        targetDirection = newGravity;
        targetQuaternion = RotationUtil.getWorldRotationQuaternion(newGravity).copy();

        animStartTimeMs = now;
        isAnimating = true;
    }

    public static Quaternion getCurrentQuaternion(float tickDelta) {
        if (!isAnimating) {
            return RotationUtil.getWorldRotationQuaternion(targetDirection);
        }

        long elapsedMs = System.currentTimeMillis() - animStartTimeMs;
        float durationMs = ANIMATION_DURATION_TICKS * 50.0f;
        float progress = Math.min(1.0f, Math.max(0.0f, elapsedMs / durationMs));

        if (progress >= 1.0f) {
            isAnimating = false;
            return targetQuaternion;
        }

        float easedProgress = progress * progress * (3.0f - 2.0f * progress);

        return QuaternionUtil.slerp(startQuaternion, targetQuaternion, easedProgress);
    }

    public static boolean isAnimating() {
        return isAnimating;
    }

    public static Direction getTargetDirection() {
        return targetDirection;
    }
}
