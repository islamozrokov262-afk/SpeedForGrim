package ru.timer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class TimerMod implements ClientModInitializer {
    public static KeyBinding escapeKey;
    public static boolean isBoosting = false; // Наш переключатель

    @Override
    public void onInitializeClient() {
        // Создаем категорию (позволяет переназначить кнопку в настройках)
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("timer", "main"));
        
        // Кнопка по умолчанию - V
        escapeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.timer.escape", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Проверяем нажатие кнопки
            while (escapeKey.wasPressed()) {
                isBoosting = !isBoosting; // Меняем состояние
                
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("TimerEscape: " + (isBoosting ? "§aON" : "§cOFF")), true);
                }
                
                // Если выключили - принудительно сбрасываем таймер
                if (!isBoosting) {
                    TimerManager.enabled = false;
                    TimerManager.stopCycle(client); 
                }
            }

            // Если переключатель включен - работаем
            if (isBoosting) {
                TimerManager.enabled = true;
                TimerManager.onTick(client);
            }
        });
    }
}
