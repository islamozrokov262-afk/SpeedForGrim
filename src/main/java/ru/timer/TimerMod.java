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

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("timer", "main"));
        
        // Кнопка для активации буста (по умолчанию V)
        escapeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.timer.escape", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Если кнопка зажата - включаем режим побега
            TimerManager.enabled = escapeKey.isPressed();
            
            if (TimerManager.enabled) {
                TimerManager.onTick(client);
            }
        });
    }
}
