package ru.timer;

import net.minecraft.client.MinecraftClient;

public class TimerManager {
    public static float TIMER = 1.0f;
    public static boolean enabled = false;

    // Безопасная скорость. 1.15 - это +15% скорости (почти незаметно для Grim)
    private static final float BOOST_TIMER = 1.15f; 
    private static final float NORMAL_TIMER = 1.0f;

    public static void onTick(MinecraftClient mc) {
        if (mc.player == null || !enabled) {
            if (TIMER != NORMAL_TIMER) {
                stopCycle(mc);
            }
            return;
        }

        // Если мы движемся (жмем WASD)
        if (mc.player.input.playerInput.forward() || mc.player.input.playerInput.backward() || 
            mc.player.input.playerInput.left() || mc.player.input.playerInput.right()) {
            
            // Заставляем спринтовать (без прыжков)
            mc.options.sprintKey.setPressed(true);
            TIMER = BOOST_TIMER;
        } else {
            // Если отпустили WASD - сбрасываем
            if (TIMER != NORMAL_TIMER) {
                stopCycle(mc);
            }
        }
    }

    public static void stopCycle(MinecraftClient mc) {
        TIMER = NORMAL_TIMER;
        if (mc.options != null) {
            mc.options.sprintKey.setPressed(false);
        }
    }
}
