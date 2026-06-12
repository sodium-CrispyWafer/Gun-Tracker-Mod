package com.crispywafer.crispywaferguntracker;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = CrispyWaferGunTrackerMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Keybindings {
    // 按键绑定对象（懒加载）
    public static KeyMapping toggleAimKey;
    public static KeyMapping flickKey;

    // 注册按键（在 MOD 事件总线上）
    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        // Alt键持续瞄准，默认Key为Left Alt
        toggleAimKey = new KeyMapping(
                "key.crispywaferguntrackermod.toggle_aim",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT,
                "key.categories.crispywaferguntrackermod"
        );
        // 鼠标侧键5快速甩枪（鼠标按键代码默认是 GLFW_MOUSE_BUTTON_5）
        flickKey = new KeyMapping(
                "key.crispywaferguntrackermod.flick",
                InputConstants.Type.MOUSE,
                GLFW.GLFW_MOUSE_BUTTON_5,
                "key.categories.crispywaferguntrackermod"
        );
        event.register(toggleAimKey);
        event.register(flickKey);
    }
}