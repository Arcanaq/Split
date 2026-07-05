package com.arcana.split.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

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
               for (BlockPos pos : msg.selected){
                   plr.world.destroyBlock(pos, true);
               }
            });
            return null;
        }
    }
}
