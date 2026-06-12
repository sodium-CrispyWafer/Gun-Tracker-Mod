package com.crispywafer.crispywaferguntracker;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CrispyWaferGunTrackerMod.MODID)
public class CrispyWaferGunTrackerMod {
    public static final String MODID = "crispywaferguntrackermod";
    private static final Logger LOGGER = LogManager.getLogger();

    public CrispyWaferGunTrackerMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::clientSetup);

        // 注册配置屏幕工厂，注意 lambda 必须接收两个参数并返回 Screen
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (minecraft, screen) -> Config.createConfigScreen(minecraft, screen)
                )
        );

        // 注册事件处理器
        MinecraftForge.EVENT_BUS.register(TargetSelector.INSTANCE);
        MinecraftForge.EVENT_BUS.register(AimHandler.class);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("CrispyWaferGunTrackerMod client setup complete.");
        Config.register();
    }
}