package com.arcana.split.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.PlayerMainInvWrapper;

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
        public static void insert(EntityPlayerMP plr, IItemHandler handler, ItemStack stack){
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(handler, stack, false);
            plr.addItemStackToInventory(remainder);
        }

        public static void extract(IItemHandler inv, IItemHandler handler, int slot){
            ItemStack stack = handler.extractItem(slot, 64, true);
            if (stack.isEmpty()) return;
            ItemStack remainder = ItemHandlerHelper.insertItem(inv, stack, true);
            int amount = stack.getCount() - remainder.getCount();
            if (amount <= 0) return;
            ItemStack extract = handler.extractItem(slot, amount, false);
            ItemHandlerHelper.insertItem(inv, extract, false);
        }

        public static IItemHandler getHandlerAtPos(World world, BlockPos pos){
            TileEntity tile = world.getTileEntity(pos);
            if (tile == null) return null;
            if (!tile.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) return null;
            return tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        }

        @Override
        public IMessage onMessage(PacketSplit msg, MessageContext ctx) {
            int containerCount = msg.selected.size();
            EntityPlayerMP plr = ctx.getServerHandler().player;
            if (plr == null) return null;
            Minecraft mc = Minecraft.getMinecraft();
            mc.addScheduledTask(()->{
                ItemStack held = plr.getHeldItemMainhand();
                if (held.isEmpty()) {
                    IItemHandler inv = new PlayerMainInvWrapper(plr.inventory);
                    for (BlockPos pos : msg.selected) {
                        IItemHandler handler = getHandlerAtPos(plr.world, pos);
                        if (handler == null) continue;
                        for (int i = 0; i < handler.getSlots(); i++){
                            extract(inv, handler, i);
                        }
                    }
                } else {
                    plr.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
                    ItemStack template = held.copy();
                    template.setCount(held.getCount()/containerCount);
                    for (int i = 0; i < containerCount; i++){
                        IItemHandler handler = getHandlerAtPos(plr.world, msg.selected.get(i));
                        if (handler == null) continue;
                        ItemStack stack = template.copy();
                        if (i < held.getCount()%containerCount){
                            stack.grow(1);
                        }
                        insert(plr, handler, stack);
                    }
                }
            });
            return null;
        }
    }
}
