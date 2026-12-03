package com.example.modid;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("modid")
public class Modid {
    public static final String MODID = "modid";
    public static final String NAME = "Mod Contoh";

    public Modid() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        IEventBus forgeEventBus = MinecraftForge.EVENT_BUS;
        System.out.println("[" + NAME + "] Aktif di Minecraft 1.16.5");
    }
}
