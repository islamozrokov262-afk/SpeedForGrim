package ru.timer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class TimerManager {
    public static float TIMER = 1.0f;
    public static boolean enabled = false; // Включается кнопкой

    private static final float BOOST_TIMER = 1.7f;
    private static final float NORMAL_TIMER = 1.0f;

    private static boolean cycleActive = false;
    private static boolean airborne = false;
    private static int completedJumps = 0;

    private static boolean sendingSilent = false;
    private static final Queue<CommonPongC2SPacket> delayedPongs = new ConcurrentLinkedQueue<>();

    public static void onTick(MinecraftClient mc) {
        if (mc.player == null || !enabled) {
            if (cycleActive) stopCycle(mc);
            return;
        }

        // Если мы просто бежим, включаем буст
        if (mc.player.input.playerInput.forward() || mc.player.input.playerInput.backward() || 
            mc.player.input.playerInput.left() || mc.player.input.playerInput.right()) {
            
            if (!cycleActive) {
                cycleActive = true;
                completedJumps = 0;
            }

            // Заставляем спринтовать и прыгать
            mc.options.sprintKey.setPressed(true);
            if (mc.player.verticalCollision) {
                mc.options.jumpKey.setPressed(true);
                if (airborne) {
                    airborne = false;
                    completedJumps++;
                }
            } else {
                airborne = true;
            }

            // Если прыгнули слишком много раз, делаем микро-паузу (сброс пакетов)
            if (completedJumps >= 4 && mc.player.getVelocity().y <= 0.0D) {
                flushTransactions();
                completedJumps = 0;
            }

            TIMER = BOOST_TIMER;
        } else {
            // Если стоим - выключаем таймер, чтобы не палиться
            if (cycleActive) stopCycle(mc);
        }
    }

    private static void stopCycle(MinecraftClient mc) {
        flushTransactions();
        cycleActive = false;
        airborne = false;
        completedJumps = 0;
        TIMER = NORMAL_TIMER;
        if (mc.options != null) {
            mc.options.sprintKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
        }
    }

    private static void flushTransactions() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getNetworkHandler() == null) return;
        CommonPongC2SPacket packet;
        sendingSilent = true;
        try {
            while ((packet = delayedPongs.poll()) != null) {
                mc.getNetworkHandler().sendPacket(packet);
            }
        } finally {
            sendingSilent = false;
        }
    }

    public static boolean onSendPacket(Object packet) {
        if (sendingSilent) return false;
        if (cycleActive && packet instanceof CommonPongC2SPacket pong) {
            delayedPongs.add(pong);
            return true; // Задерживаем Pong, чтобы Grim не спалил Timer
        }
        return false;
    }

    public static void onReceivePacket(Object packet) {
        if (cycleActive && packet instanceof PlayerPositionLookS2CPacket) {
            flushTransactions(); // Если телепортнуло - сбрасываем очередь
        }
    }
}
