package com.arcana.split.client;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;

public class Render {
    public static void renderTileOverlays(RenderWorldLastEvent e){
        if (!Selection.selecting || Selection.selected.isEmpty()) return;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableDepth();
        GlStateManager.disableTexture2D();
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.world;
        EntityPlayerSP plr = mc.player;
        for (BlockPos pos : Selection.selected) {
            IBlockState state = world.getBlockState(pos);
            AxisAlignedBB aabb = state.getCollisionBoundingBox(world, pos);
            if (aabb == null) continue;
            float partialTicks = e.getPartialTicks();
            double plrX = plr.lastTickPosX + (plr.posX - plr.lastTickPosX) * partialTicks;
            double plrY = plr.lastTickPosY + (plr.posY - plr.lastTickPosY) * partialTicks;
            double plrZ = plr.lastTickPosZ + (plr.posZ - plr.lastTickPosZ) * partialTicks;
            double renderX = pos.getX() - plrX;
            double renderY = pos.getY() - plrY;
            double renderZ = pos.getZ() - plrZ;
            RenderGlobal.drawSelectionBoundingBox(aabb.offset(renderX, renderY, renderZ).grow(.002D), 1f, 1f, 1f ,.75f);
        }
        GlStateManager.enableTexture2D();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    public static void renderHud(RenderGameOverlayEvent.Post e){
        if (!Selection.selecting || Selection.selected.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP plr = mc.player;
        ItemStack held = plr.getHeldItem(EnumHand.MAIN_HAND);
        FontRenderer fontRenderer = mc.fontRenderer;
        ScaledResolution res = e.getResolution();
        int x = res.getScaledWidth()/2 + 16;
        int y = res.getScaledHeight()/2;
        if (held.isEmpty()){
            fontRenderer.drawStringWithShadow("Extracting from " + Selection.selected.size() + ((Selection.selected.size() > 1) ? " inventories": " inventory"), x, y, 0xFFFFFF);
        } else{
            String firstText = "Splitting ";
            int offset = fontRenderer.getStringWidth(firstText);
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemIntoGUI(held, x+offset, y-4);
            mc.getRenderItem().renderItemOverlayIntoGUI(fontRenderer, held, x+offset, y-4, null);
            fontRenderer.drawStringWithShadow(firstText, x, y, 0xFFFFFF);
            fontRenderer.drawStringWithShadow("between " + Selection.selected.size() + ((Selection.selected.size() > 1) ? " inventories": " inventory"), x+offset+24, y, 0xFFFFFF);
            RenderHelper.disableStandardItemLighting();
        }
    }
}
