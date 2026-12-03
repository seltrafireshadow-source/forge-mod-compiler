package com.example.modid;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = Modid.MODID, name = Modid.NAME, version = Modid.VERSION)
public class Modid {
    public static final String MODID = "modid";
    public static final String NAME = "Mod Contoh";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        System.out.println("[" + NAME + "] Aktif di Minecraft 1.12.2");
    }
}
