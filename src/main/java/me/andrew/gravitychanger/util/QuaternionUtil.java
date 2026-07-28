package me.andrew.gravitychanger.util;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Quaternion;

public abstract class QuaternionUtil {
    public static float magnitude(Quaternion quaternion) {
        return MathHelper.sqrt(quaternion.getW() * quaternion.getW() + quaternion.getX() * quaternion.getX() + quaternion.getY() * quaternion.getY() + quaternion.getZ() * quaternion.getZ());
    }

    public static float magnitudeSq(Quaternion quaternion) {
        return quaternion.getW() * quaternion.getW() + quaternion.getX() * quaternion.getX() + quaternion.getY() * quaternion.getY() + quaternion.getZ() * quaternion.getZ();
    }

    public static void inverse(Quaternion quaternion) {
        quaternion.conjugate();
        quaternion.scale(1.0F / magnitudeSq(quaternion));
    }

    public static Quaternion slerp(Quaternion q1, Quaternion q2, float t) {
        float w1 = q1.getW(), x1 = q1.getX(), y1 = q1.getY(), z1 = q1.getZ();
        float w2 = q2.getW(), x2 = q2.getX(), y2 = q2.getY(), z2 = q2.getZ();

        float dot = w1 * w2 + x1 * x2 + y1 * y2 + z1 * z2;

        if (dot < 0.0f) {
            w2 = -w2;
            x2 = -x2;
            y2 = -y2;
            z2 = -z2;
            dot = -dot;
        }

        if (dot > 0.9995f) {
            float w = w1 + t * (w2 - w1);
            float x = x1 + t * (x2 - x1);
            float y = y1 + t * (y2 - y1);
            float z = z1 + t * (z2 - z1);
            Quaternion result = new Quaternion(x, y, z, w);
            result.normalize();
            return result;
        }

        float theta0 = (float) Math.acos(MathHelper.clamp(dot, -1.0f, 1.0f));
        float theta = theta0 * t;
        float sinTheta = (float) Math.sin(theta);
        float sinTheta0 = (float) Math.sin(theta0);

        float s1 = (float) Math.cos(theta) - dot * sinTheta / sinTheta0;
        float s2 = sinTheta / sinTheta0;

        return new Quaternion(
            s1 * x1 + s2 * x2,
            s1 * y1 + s2 * y2,
            s1 * z1 + s2 * z2,
            s1 * w1 + s2 * w2
        );
    }
}
