package com.example.cheatclient.util;

import net.minecraft.client.Minecraft;

import java.util.HashSet;
import java.util.Set;

/** Общая гамма для Fullbright и XRay, чтобы они не мешали друг другу. */
public final class GammaHelper {
    private static final double BRIGHT = 100.0;
    private static final Set<Object> USERS = new HashSet<>();
    private static double previous = 1.0;

    private GammaHelper() {
    }

    public static void request(Object user) {
        if (USERS.isEmpty()) {
            // Если в options.txt осталась «яркая» гамма, вернём потом обычную
            previous = Math.min(Minecraft.getInstance().options.gamma, 1.0);
        }
        USERS.add(user);
        apply();
    }

    public static void release(Object user) {
        if (USERS.remove(user) && USERS.isEmpty()) {
            Minecraft.getInstance().options.gamma = previous;
        }
    }

    public static void apply() {
        if (!USERS.isEmpty()) {
            Minecraft.getInstance().options.gamma = BRIGHT;
        }
    }
}
