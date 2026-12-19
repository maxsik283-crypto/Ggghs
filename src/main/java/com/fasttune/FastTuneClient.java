package com.fasttune;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * FastTune — клиентская оптимизация.
 *
 * Что делает в режиме "включено":
 *  - частицы: "Минимум"
 *  - дальность прорисовки сущностей: 50%
 *  - не рисует сущности дальше {@link #ENTITY_CULL_DISTANCE} блоков (см. миксин)
 *
 * Остальные настройки графики игрока не затрагиваются.
 * F8 — переключить режим. Исходные настройки игрока запоминаются и восстанавливаются при выключении.
 */
public class FastTuneClient implements ClientModInitializer {

    /** Сущности дальше этого расстояния (в блоках) не рендерятся. */
    public static final double ENTITY_CULL_DISTANCE = 48.0;

    private static boolean enabled = true;
    private static boolean applied = false;

    // сохранённые настройки игрока
    private static ParticlesMode savedParticles;
    private static double savedEntityScaling;

    private static KeyBinding toggleKey;

    public static boolean isEnabled() {
        return enabled;
    }

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fasttune.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                "category.fasttune"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.translatable(
                            enabled ? "message.fasttune.on" : "message.fasttune.off"), true);
                }
            }
            sync(client);
        });
    }

    /** Применяет или откатывает настройки, когда состояние режима изменилось. */
    private static void sync(MinecraftClient client) {
        GameOptions options = client.options;
        if (options == null) return;

        if (enabled && !applied) {
            savedParticles = options.getParticles().getValue();
            savedEntityScaling = options.getEntityDistanceScaling().getValue();

            options.getParticles().setValue(ParticlesMode.MINIMAL);
            options.getEntityDistanceScaling().setValue(0.5);
            applied = true;
        } else if (!enabled && applied) {
            if (savedParticles != null) {
                options.getParticles().setValue(savedParticles);
            }
            options.getEntityDistanceScaling().setValue(savedEntityScaling);
            applied = false;
        }
    }
}
