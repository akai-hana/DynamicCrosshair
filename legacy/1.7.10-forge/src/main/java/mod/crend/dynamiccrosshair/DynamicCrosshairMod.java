package mod.crend.dynamiccrosshair;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;
import mod.crend.dynamiccrosshair.client.ClientEventHandler;
import mod.crend.dynamiccrosshair.component.CrosshairComponent;
import mod.crend.dynamiccrosshair.config.ConfigHandler;
import mod.crend.dynamiccrosshair.style.CrosshairStyleManager;
import net.minecraftforge.common.MinecraftForge;

import java.io.File;

@Mod(modid = DynamicCrosshairMod.MODID, name = "Dynamic Crosshair", version = DynamicCrosshairMod.VERSION,
        acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*")
public class DynamicCrosshairMod {
    public static final String MODID = "dynamiccrosshair";
    public static final String VERSION = "9.10";

    public static ConfigHandler config;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (FMLCommonHandler.instance().getSide() != Side.CLIENT) {
            return;
        }
        File configFile = new File(event.getModConfigurationDirectory(), "dynamiccrosshair.cfg");
        config = new ConfigHandler(configFile);
        config.save();
        CrosshairComponent.init();
        CrosshairStyleManager.INSTANCE.init(event.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (FMLCommonHandler.instance().getSide() != Side.CLIENT) {
            return;
        }
        ClientEventHandler handler = new ClientEventHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance().bus().register(handler);
    }
}
