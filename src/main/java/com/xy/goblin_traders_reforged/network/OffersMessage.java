package com.xy.goblin_traders_reforged.network;

import com.xy.goblin_traders_reforged.GoblinTraders;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/**
 * The trades of a window that is already open. The client takes the vanilla packet for this only while the vanilla
 * trade screen is up, so a mod with a trade screen of its own would keep the old list. This one goes to the window.
 */
public class OffersMessage implements IMessage
{
    /** Channel names end at 20 letters. */
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("goblin_traders");

    private int windowId;
    private PacketBuffer offers;

    public OffersMessage() {}

    private OffersMessage(int windowId, PacketBuffer offers)
    {
        this.windowId = windowId;
        this.offers = offers;
    }

    public static void register()
    {
        CHANNEL.registerMessage(Handler.class, OffersMessage.class, 0, Side.CLIENT);
    }

    /** Sends a list in the vanilla layout, as {@code MerchantRecipeList.writeToBuf} makes it. */
    public static void send(EntityPlayerMP player, int windowId, PacketBuffer offers)
    {
        CHANNEL.sendTo(new OffersMessage(windowId, offers), player);
    }

    @Override
    public void toBytes(ByteBuf buffer)
    {
        buffer.writeInt(this.windowId);
        buffer.writeBytes(this.offers, this.offers.readerIndex(), this.offers.readableBytes());
    }

    @Override
    public void fromBytes(ByteBuf buffer)
    {
        this.windowId = buffer.readInt();
        this.offers = new PacketBuffer(Unpooled.buffer(buffer.readableBytes()));
        this.offers.writeBytes(buffer);
    }

    public static class Handler implements IMessageHandler<OffersMessage, IMessage>
    {
        @Override
        public IMessage onMessage(OffersMessage message, MessageContext context)
        {
            GoblinTraders.PROXY.showOffers(message.windowId, message.offers);
            return null;
        }
    }
}
