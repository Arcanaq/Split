package com.arcana.split.client;

import com.arcana.split.Tags;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Tags.MOD_ID)
public class ClientEventHandler {

    @SubscribeEvent
    public static void onInput(InputEvent.KeyInputEvent e){
        if (ClientProxy.keybinds[0].isKeyDown()) Selection.selecting = true;
        else if (Selection.selecting) {
            Selection.selecting = false;
            Selection.confirm();
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e){
        if (Selection.selecting){
            Selection.select();
        }
    }

    @SubscribeEvent
    public static void onRender(RenderWorldLastEvent e){
        Render.renderTileOverlays(e);
    }

    @SubscribeEvent
    public static void onRenderUI(RenderGameOverlayEvent.Post e){
        if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT){
            Render.renderHud(e);
        }
    }
}
