package de.nightmxre.glutland;

import de.nightmxre.glutland.net.Network;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;

@Mod(Glutland.ID)
public class Glutland {
    public static final String ID = "glutland";

    public Glutland() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Registry.register(bus);
        Network.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, Config.SPEC);
    }
}
