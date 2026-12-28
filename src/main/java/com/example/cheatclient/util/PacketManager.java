package com.example.cheatclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.network.IPacket;
import net.minecraft.network.play.client.CPlayerPacket;

/** Отправка пакетов серверу. */
public final class PacketManager {
    private PacketManager() {
    }

    public static void send(IPacket<?> packet) {
        ClientPlayNetHandler handler = Minecraft.getInstance().getConnection();
        if (handler != null) {
            handler.send(packet);
        }
    }

    public static void sendPosition(double x, double y, double z, boolean onGround) {
        send(new CPlayerPacket.PositionPacket(x, y, z, onGround));
    }

    public static void sendOnGround(boolean onGround) {
        send(new CPlayerPacket(onGround));
    }
}
