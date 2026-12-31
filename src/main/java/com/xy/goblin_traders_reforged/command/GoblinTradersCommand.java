package com.xy.goblin_traders_reforged.command;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import com.xy.goblin_traders_reforged.trades.TradeItems;
import com.xy.goblin_traders_reforged.trades.TradeManager;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;
import net.minecraft.world.WorldServer;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** What a pack author needs in game: reading the trade files again, and writing an item down the way they do. */
public class GoblinTradersCommand extends CommandBase
{
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final String KEY = "commands.goblin_traders_reforged.";
    /** The most problems shown in the chat. */
    private static final int MAX_PROBLEMS = 8;

    @Override
    public String getName()
    {
        return "goblintraders";
    }

    @Override
    public String getUsage(ICommandSender sender)
    {
        return KEY + "usage";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException
    {
        if (args.length == 1 && args[0].equals("reload"))
        {
            this.reload(server, sender);
        }
        else if (args.length == 1 && args[0].equals("hand"))
        {
            describe(getCommandSenderAsPlayer(sender));
        }
        else
        {
            throw new WrongUsageException(this.getUsage(sender));
        }
    }

    /** The goblins that are around pick new trades, so that a change can be seen at once. */
    private void reload(MinecraftServer server, ICommandSender sender)
    {
        List<String> problems = TradeManager.instance().load();
        int goblins = 0;
        for (WorldServer world : server.worlds)
        {
            for (Entity entity : new ArrayList<>(world.loadedEntityList))
            {
                if (entity instanceof AbstractGoblinEntity)
                {
                    ((AbstractGoblinEntity) entity).renewTrades();
                    goblins++;
                }
            }
        }
        notifyCommandListener(sender, this, KEY + "reload", TradeManager.instance().size(), goblins);

        if (!problems.isEmpty())
        {
            sender.sendMessage(colored(new TextComponentTranslation(KEY + "problems", problems.size()), TextFormatting.RED));
            problems.stream().limit(MAX_PROBLEMS)
                    .forEach(problem -> sender.sendMessage(colored(new TextComponentString(problem), TextFormatting.RED)));
        }
    }

    private static void describe(EntityPlayer player) throws CommandException
    {
        ItemStack stack = player.getHeldItemMainhand();
        if (stack.isEmpty())
        {
            throw new CommandException(KEY + "hand.empty");
        }

        String json = GSON.toJson(TradeItems.write(stack));
        Constants.LOG.info("Held item: {}", json);
        ITextComponent line = new TextComponentString(json);
        line.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, json));
        line.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponentTranslation(KEY + "hand.copy")));
        player.sendMessage(line);

        String ores = Arrays.stream(OreDictionary.getOreIDs(stack)).mapToObj(OreDictionary::getOreName).sorted()
                .collect(Collectors.joining(", "));
        if (!ores.isEmpty())
        {
            player.sendMessage(colored(new TextComponentTranslation(KEY + "hand.ores", ores), TextFormatting.GRAY));
        }
    }

    private static ITextComponent colored(ITextComponent text, TextFormatting color)
    {
        text.getStyle().setColor(color);
        return text;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target)
    {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "reload", "hand") : Collections.emptyList();
    }
}
