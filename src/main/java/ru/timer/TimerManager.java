package ru.timer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class TimerManager {
    public static float TIMER = 1.0f;
    public static boolean enabled = false;

    private static final float BOOST_TIMER = 1.3f; // Снизили с 1.7 до 1.3, чтобы Grim не так сильно палил
    private static final float NORMAL_TIMER = 1.0f;

    private static boolean cycleActive = false;
    private static boolean sendingSilent = false;
    private static final Queue<CommonPongC2SPacket> delayedPongs = new ConcurrentLinkedQueue<>();

    public static void onTick(MinecraftClient mc) {
        if (mc.player == null || !enabled) {
            if (cycleActive) stopCycle(mc);
            return;
        }

        // Если мы движемся (жмем WASD)
        if (mc.player.input.playerInput.forward() || mc.player.input.playerInput.backward() || 
            mc.player.input.playerInput.left() || mc.player.input.playerInput.right()) {
            
            if (!cycleActive) {
                cycleActive = true;
            }

            // Заставляем спринтовать (прыжки убрали, будешь прыгать сам)
            mc.options.sprintKey.setPressed(true);
            
            TIMER = BOOST_TIMER;
        } else {
            // Если отпустили WASD - сбрасываем таймер, чтобы не тратить пакеты
            if (cycleActive) stopCycle(mc);
        }
    }

    public static void stopCycle(MinecraftClient mc) {
        flushTransactions();
        cycleActive = false;
        TIMER = NORMAL_TIMER;
        if (mc.options != null) {
            mc.options.sprintKey.setPressed(false);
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
            return true; // Задерживаем отправку
        }
        return false;
    }

    public static void onReceivePacket(Object packet) {
        // Если сервер нас телепортирует (ловит на чите) - мгновенно сбрасываем всё
        if (packet instanceof PlayerPositionLookS2CPacket) {
            MinecraftClient mc = MinecraftClient.getInstance();
            flushTransactions(); // Выпускаем все Pong'и
            TIMER = NORMAL_TIMER; // Сбрасываем скорость в норму
            cycleActive = false;
            if (mc.options != null) {
                mc.options.sprintKey.setPressed(false);
            }
        }
    }
}
