package com.example.cheatclient.util;

import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.math.vector.Vector3d;

/** Расчёт направления движения. */
public final class MoveUtil {
    private MoveUtil() {
    }

    /** Горизонтальный вектор по нажатым клавишам и повороту камеры. */
    public static Vector3d direction(ClientPlayerEntity player, double speed) {
        double forward = player.input.forwardImpulse;
        double strafe = player.input.leftImpulse;
        double length = Math.sqrt(forward * forward + strafe * strafe);
        if (length < 1.0E-4) {
            return new Vector3d(0, 0, 0);
        }
        forward /= length;
        strafe /= length;
        double yaw = Math.toRadians(player.yRot);
        double x = (strafe * Math.cos(yaw) - forward * Math.sin(yaw)) * speed;
        double z = (forward * Math.cos(yaw) + strafe * Math.sin(yaw)) * speed;
        return new Vector3d(x, 0, z);
    }
}
