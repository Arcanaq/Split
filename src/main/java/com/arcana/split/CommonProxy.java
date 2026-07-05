package com.arcana.split;

import com.arcana.split.network.PacketHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {
    public void preInit(FMLPreInitializationEvent e){

    }

    public void init(FMLInitializationEvent e){
        PacketHandler.registerMessages();
    }

    public void postInit(FMLPostInitializationEvent e){

    }
}
