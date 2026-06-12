package com.crispywafer.crispywaferguntracker;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod.EventBusSubscriber(modid = CrispyWaferGunTrackerMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final Logger LOGGER = LogManager.getLogger();

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.DoubleValue CONTINUOUS_SPEED;
    public static final ForgeConfigSpec.DoubleValue FLICK_SPEED;
    public static final ForgeConfigSpec.DoubleValue FLICK_RETURN_SPEED;
    public static final ForgeConfigSpec.IntValue AIM_SUBSTEPS;   // 新增：子步数

    public static double continuousSpeed = 0.25;
    public static double flickSpeed = 1.0;
    public static double flickReturnSpeed = 0.5;
    public static int aimSubsteps = 4;                          // 默认4步

    private static boolean configLoaded = false;

    static {
        BUILDER.push("aim_settings");
        CONTINUOUS_SPEED = BUILDER
                .comment("持续瞄准平滑速度 (0.0-1.0，值越大越快)")
                .defineInRange("continuous_speed", 0.25, 0.0, 1.0);
        FLICK_SPEED = BUILDER
                .comment("侧键5甩枪速度 (0.0-1.0，1.0=瞬间)")
                .defineInRange("flick_speed", 1.0, 0.0, 1.0);
        FLICK_RETURN_SPEED = BUILDER
                .comment("松开侧键5后归位速度 (0.0-1.0，1.0=瞬间，越小越慢)")
                .defineInRange("flick_return_speed", 0.5, 0.0, 1.0);
        AIM_SUBSTEPS = BUILDER
                .comment("每 tick 分解的子步数（2-8，越大越平滑，但性能略降）")
                .defineInRange("aim_substeps", 4, 2, 8);
        BUILDER.pop();

        CLIENT_SPEC = BUILDER.build();
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
    }

    @SuppressWarnings("removal")
    public static void sync() {
        try {
            continuousSpeed = CONTINUOUS_SPEED.get();
            flickSpeed = FLICK_SPEED.get();
            flickReturnSpeed = FLICK_RETURN_SPEED.get();
            aimSubsteps = AIM_SUBSTEPS.get();
            configLoaded = true;
            LOGGER.info("Config loaded: cont={}, flick={}, ret={}, substeps={}",
                    continuousSpeed, flickSpeed, flickReturnSpeed, aimSubsteps);
        } catch (IllegalStateException e) {
            LOGGER.warn("Config not yet loaded, using defaults");
            configLoaded = false;
        }

        AimHandler.CONTINUOUS_SMOOTH_SPEED = continuousSpeed;
        AimHandler.FLICK_SPEED = flickSpeed;
        AimHandler.FLICK_RETURN_SPEED = flickReturnSpeed;
        AimHandler.AIM_SUBSTEPS = aimSubsteps;   // 同步子步数
    }

    @SubscribeEvent
    public static void onModConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() == CLIENT_SPEC) {
            sync();
        }
    }

    public static Screen createConfigScreen(Minecraft minecraft, Screen parentScreen) {
        return new ConfigScreen(parentScreen);
    }

    static class ConfigScreen extends Screen {
        private final Screen parent;
        private double tempContinuousSpeed;
        private double tempFlickSpeed;
        private double tempFlickReturnSpeed;
        private int tempAimSubsteps;

        protected ConfigScreen(Screen parentScreen) {
            super(Component.translatable("crispywaferguntrackermod.config.title"));
            this.parent = parentScreen;
        }

        @Override
        protected void init() {
            super.init();

            if (!configLoaded) sync();

            tempContinuousSpeed = continuousSpeed;
            tempFlickSpeed = flickSpeed;
            tempFlickReturnSpeed = flickReturnSpeed;
            tempAimSubsteps = aimSubsteps;

            int centerX = this.width / 2;
            int startY = this.height / 6;
            int sliderWidth = 240;
            int sliderHeight = 20;
            int labelX = centerX - sliderWidth / 2;

            this.addRenderableWidget(new StringWidget(centerX, startY - 20, this.title, this.font));

            // 持续瞄准速度滑块
            int y = startY;
            this.addRenderableWidget(new StringWidget(labelX, y - 10, sliderWidth, 10,
                    Component.translatable("crispywaferguntrackermod.config.continuous_speed"), this.font));
            AbstractSliderButton continuousSlider = new AbstractSliderButton(labelX, y, sliderWidth, sliderHeight,
                    Component.empty(), tempContinuousSpeed) {
                {
                    this.updateMessage();
                }
                @Override
                protected void updateMessage() {
                    this.setMessage(Component.literal(String.format("%.2f", this.value)));
                }
                @Override
                protected void applyValue() {
                    tempContinuousSpeed = this.value;
                    continuousSpeed = this.value;
                    AimHandler.CONTINUOUS_SMOOTH_SPEED = this.value;
                }
            };
            this.addRenderableWidget(continuousSlider);

            // 甩枪速度滑块
            y += 40;
            this.addRenderableWidget(new StringWidget(labelX, y - 10, sliderWidth, 10,
                    Component.translatable("crispywaferguntrackermod.config.flick_speed"), this.font));
            AbstractSliderButton flickSlider = new AbstractSliderButton(labelX, y, sliderWidth, sliderHeight,
                    Component.empty(), tempFlickSpeed) {
                {
                    this.updateMessage();
                }
                @Override
                protected void updateMessage() {
                    this.setMessage(Component.literal(String.format("%.2f", this.value)));
                }
                @Override
                protected void applyValue() {
                    tempFlickSpeed = this.value;
                    flickSpeed = this.value;
                    AimHandler.FLICK_SPEED = this.value;
                }
            };
            this.addRenderableWidget(flickSlider);

            // 归位速度滑块
            y += 40;
            this.addRenderableWidget(new StringWidget(labelX, y - 10, sliderWidth, 10,
                    Component.translatable("crispywaferguntrackermod.config.flick_return_speed"), this.font));
            AbstractSliderButton returnSlider = new AbstractSliderButton(labelX, y, sliderWidth, sliderHeight,
                    Component.empty(), tempFlickReturnSpeed) {
                {
                    this.updateMessage();
                }
                @Override
                protected void updateMessage() {
                    this.setMessage(Component.literal(String.format("%.2f", this.value)));
                }
                @Override
                protected void applyValue() {
                    tempFlickReturnSpeed = this.value;
                    flickReturnSpeed = this.value;
                    AimHandler.FLICK_RETURN_SPEED = this.value;
                }
            };
            this.addRenderableWidget(returnSlider);

            // 子步数滑块（整数，2~8）
            y += 40;
            this.addRenderableWidget(new StringWidget(labelX, y - 10, sliderWidth, 10,
                    Component.translatable("crispywaferguntrackermod.config.aim_substeps"), this.font));
            // 使用 AbstractSliderButton 并转换为整数
            AbstractSliderButton substepSlider = new AbstractSliderButton(labelX, y, sliderWidth, sliderHeight,
                    Component.empty(), (tempAimSubsteps - 2) / 6.0) {  // 将 2~8 映射到 0~1
                {
                    this.updateMessage();
                }
                @Override
                protected void updateMessage() {
                    int val = (int) Math.round(2 + this.value * 6);
                    this.setMessage(Component.literal(String.valueOf(val)));
                }
                @Override
                protected void applyValue() {
                    tempAimSubsteps = (int) Math.round(2 + this.value * 6);
                    aimSubsteps = tempAimSubsteps;
                    AimHandler.AIM_SUBSTEPS = tempAimSubsteps;
                }
            };
            this.addRenderableWidget(substepSlider);

            // 完成按钮
            int buttonWidth = 100;
            this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> {
                try {
                    if (!configLoaded) sync();
                    CONTINUOUS_SPEED.set(tempContinuousSpeed);
                    FLICK_SPEED.set(tempFlickSpeed);
                    FLICK_RETURN_SPEED.set(tempFlickReturnSpeed);
                    AIM_SUBSTEPS.set(tempAimSubsteps);
                    CLIENT_SPEC.save();
                } catch (Exception e) {
                    LOGGER.error("Failed to save config", e);
                }
                this.minecraft.setScreen(parent);
            }).bounds(centerX - buttonWidth / 2, this.height - 40, buttonWidth, 20).build());
        }
    }
}