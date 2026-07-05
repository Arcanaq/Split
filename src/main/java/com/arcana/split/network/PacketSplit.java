package com.arcana.split.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

public class PacketSplit implements IMessage {
    private List<BlockPos> selected;

    public PacketSplit() {}

    public PacketSplit(List<BlockPos> selected){
        this.selected = selected;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int selectedLen = buf.readInt();
        selected = new ArrayList<>(selectedLen);
        for (int i=0; i< selectedLen; i++){
            selected.add(BlockPos.fromLong(buf.readLong()));
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(selected.size());
        for (BlockPos pos : selected){
            buf.writeLong(pos.toLong());
        }
    }

    public static class Handler implements IMessageHandler<PacketSplit, IMessage>{
        @Override
        public IMessage onMessage(PacketSplit msg, MessageContext ctx) {
            EntityPlayerMP plr = ctx.getServerHandler().player;
            if (plr == null) return null;
            Minecraft mc = Minecraft.getMinecraft();
            mc.addScheduledTask(()->{
                ItemStack held = plr.getHeldItemMainhand();
                if (held.isEmpty()) {
                    for (BlockPos pos : msg.selected) {
                        TileEntity tile = plr.world.getTileEntity(pos);
                        if (tile == null) continue;
                        if (!tile.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) continue;
                        IItemHandler handler = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                        for (int i = 0; i < handler.getSlots(); i++){
                            ItemStack stack = handler.getStackInSlot(i);
                            if (stack.isEmpty()) continue;
                            boolean res = plr.addItemStackToInventory(handler.extractItem(i, stack.getMaxStackSize(), false));
                            if (res) continue;
                            EntityItem dropped = new EntityItem(plr.world, plr.posX, plr.posY, plr.posZ, stack.copy());
                            dropped.setPickupDelay(0);
                            plr.world.spawnEntity(dropped);
                        }
                    }
                } else {
                    ItemStack splitStack = held.copy();
                    splitStack.setCount(held.getCount()/msg.selected.size());
                    int largerStacks = held.getCount()%msg.selected.size();
                    int currentStack = 0;
                    plr.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
                    for (BlockPos pos : msg.selected) {
                        currentStack++;
                        TileEntity tile = plr.world.getTileEntity(pos);
                        if (tile == null) continue;
                        if (!tile.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) continue;
                        IItemHandler handler = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                        ItemStack insertStack = splitStack.copy();
                        if (currentStack <= largerStacks){
                            insertStack.grow(1);
                        }
                        ItemStack remainder = ItemHandlerHelper.insertItemStacked(handler, insertStack, false);
                        plr.addItemStackToInventory(remainder);
                    }
                }
            });
            return null;
        }
    }
}
