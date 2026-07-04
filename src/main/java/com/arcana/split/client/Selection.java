package com.arcana.split.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.CapabilityItemHandler;

import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
public class Selection {
    public static boolean selecting = false;
    public static List<BlockPos> selected = new ArrayList<>();

    public static void select(){
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) return;
        EntityPlayerSP plr = mc.player;
        World world = plr.world;
        Vec3d eyePos = plr.getPositionEyes(1);
        RayTraceResult res = world.rayTraceBlocks(eyePos, eyePos.add(plr.getLookVec().scale(10)));
        if (res == null) return;
        BlockPos pos = res.getBlockPos();
        TileEntity tile = world.getTileEntity(pos);
        if (tile == null | selected.contains(pos)) return;
        if (tile instanceof IInventory | tile.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)){
            selected.add(pos);
            plr.playSound(SoundEvents.ENTITY_ITEM_PICKUP, 1f, 1.5f);
        }
    }

    public static void confirm(){
        if (selected.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP plr = mc.player;
        World world = plr.world;
        ItemStack stack = plr.getHeldItem(EnumHand.MAIN_HAND);
        for (BlockPos pos : selected){
            // temporary cuz we want to put stuff in here not brea k it cxxjusgdjfdsk go slkeep
            world.destroyBlock(pos, true);
        }
        selected.clear();
        plr.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
    }
}
