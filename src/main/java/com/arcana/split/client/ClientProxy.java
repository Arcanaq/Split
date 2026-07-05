package com.arcana.split.client;

import com.arcana.split.CommonProxy;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy {
    public static KeyBinding[] keybinds = new KeyBinding[2];

    @Override
    public void init(FMLInitializationEvent e){
        super.init(e);
        keybinds[0] = new KeyBinding("split.bind.master", Keyboard.KEY_X, "key.categories.inventory") ;
        ClientRegistry.registerKeyBinding(keybinds[0]);
    }
}
