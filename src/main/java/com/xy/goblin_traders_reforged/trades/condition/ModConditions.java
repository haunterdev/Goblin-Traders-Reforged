package com.xy.goblin_traders_reforged.trades.condition;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.trades.condition.ConditionValues.Range;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistry;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Conditions on what other mods keep track of. The mods are only looked up when a trade uses them. */
final class ModConditions
{
    private static final Set<String> FAILED = new HashSet<>();

    /** A question to another mod, which may go wrong in ways the compiler cannot see. */
    private interface Question
    {
        boolean ask(TradeContext context) throws ReflectiveOperationException;
    }

    private ModConditions()
    {
    }

    static void register()
    {
        TradeConditions.register("stages", "gamestages", ModConditions::readStages);
        TradeConditions.register("season", "sereneseasons", ModConditions::readSeason);
        TradeConditions.register("blood_moon", "bloodmoon", ModConditions::readBloodMoon);
        TradeConditions.register("ftb_quests", "ftbquests", ModConditions::readFtbQuests);
        TradeConditions.register("better_questing", "betterquesting", ModConditions::readBetterQuesting);
        TradeConditions.register("thaumcraft_research", "thaumcraft", ModConditions::readResearch);
        TradeConditions.register("scaling_health_difficulty", "scalinghealth", ModConditions::readDifficulty);
        TradeConditions.register("reskillable", "reskillable", ModConditions::readSkills);
    }

    private static TradeCondition readStages(JsonElement value)
    {
        List<String> stages = ConditionValues.strings(value);
        Method hasStage = method("net.darkhax.gamestages.GameStageHelper", "hasStage", EntityPlayer.class, String.class);
        return guarded("gamestages", context ->
        {
            for (String stage : stages)
            {
                if (!(boolean) hasStage.invoke(null, context.getPlayer(), stage))
                {
                    return false;
                }
            }
            return true;
        });
    }

    /** A season, a part of one such as late_winter, or a tropical season such as mid_wet. */
    private static TradeCondition readSeason(JsonElement value)
    {
        String api = "sereneseasons.api.season.";
        List<String> known = new ArrayList<>();
        for (String type : new String[]{"Season", "Season$SubSeason", "Season$TropicalSeason"})
        {
            for (Object constant : type(api + type).getEnumConstants())
            {
                known.add(lowerCase(constant));
            }
        }
        Set<String> seasons = new HashSet<>();
        for (String name : ConditionValues.strings(value))
        {
            seasons.add(ConditionValues.oneOf(name, known));
        }
        Method getState = method(api + "SeasonHelper", "getSeasonState", World.class);
        Method getSeason = method(api + "ISeasonState", "getSeason");
        Method getSubSeason = method(api + "ISeasonState", "getSubSeason");
        Method getTropicalSeason = method(api + "ISeasonState", "getTropicalSeason");
        return guarded("sereneseasons", context ->
        {
            Object state = getState.invoke(null, context.getWorld());
            return seasons.contains(lowerCase(getSeason.invoke(state)))
                    || seasons.contains(lowerCase(getSubSeason.invoke(state)))
                    || seasons.contains(lowerCase(getTropicalSeason.invoke(state)));
        });
    }

    private static TradeCondition readBloodMoon(JsonElement value)
    {
        boolean wanted = value.getAsBoolean();
        String handler = "lumien.bloodmoon.server.BloodmoonHandler";
        Method isActive = method(handler, "isBloodmoonActive");
        return guarded("bloodmoon", context ->
        {
            Object instance = type(handler).getField("INSTANCE").get(null);
            return (instance != null && (boolean) isActive.invoke(instance)) == wanted;
        });
    }

    /** Finished quests, chapters or tasks by the id FTB Quests shows for them. */
    private static TradeCondition readFtbQuests(JsonElement value)
    {
        List<String> ids = ConditionValues.strings(value);
        String file = "com.feed_the_beast.ftbquests.quest.ServerQuestFile";
        Method getId = method(file, "getID", Object.class);
        Method get = method(file, "get", int.class);
        Method getData = method(file, "getData", Entity.class);
        Method isComplete = method("com.feed_the_beast.ftbquests.quest.QuestObject", "isComplete",
                type("com.feed_the_beast.ftbquests.quest.QuestData"));
        return guarded("ftbquests", context ->
        {
            Object quests = type(file).getField("INSTANCE").get(null);
            Object progress = quests == null ? null : getData.invoke(quests, context.getPlayer());
            if (progress == null)
            {
                return false;
            }
            for (String id : ids)
            {
                Object quest = get.invoke(quests, getId.invoke(quests, id));
                if (quest == null || !(boolean) isComplete.invoke(quest, progress))
                {
                    return false;
                }
            }
            return true;
        });
    }

    /** Finished quests by number. */
    private static TradeCondition readBetterQuesting(JsonElement value)
    {
        List<Integer> ids = new ArrayList<>();
        for (String id : ConditionValues.strings(value))
        {
            if (!id.matches("\\d+"))
            {
                throw new JsonParseException("\"" + id + "\" is not the number of a quest");
            }
            ids.add(Integer.parseInt(id));
        }
        Method getApi = method("betterquesting.api.api.QuestingAPI", "getAPI", type("betterquesting.api.api.ApiKey"));
        Method getPlayerId = method("betterquesting.api.api.QuestingAPI", "getQuestingUUID", EntityPlayer.class);
        Method getValue = method("betterquesting.api2.storage.IDatabase", "getValue", int.class);
        Method isComplete = method("betterquesting.api.questing.IQuest", "isComplete", UUID.class);
        return guarded("betterquesting", context ->
        {
            Object key = type("betterquesting.api.api.ApiReference").getField("QUEST_DB").get(null);
            Object quests = getApi.invoke(null, key);
            Object player = getPlayerId.invoke(null, context.getPlayer());
            for (int id : ids)
            {
                Object quest = getValue.invoke(quests, id);
                if (quest == null || !(boolean) isComplete.invoke(quest, player))
                {
                    return false;
                }
            }
            return true;
        });
    }

    private static TradeCondition readResearch(JsonElement value)
    {
        String[] research = ConditionValues.strings(value).toArray(new String[0]);
        Method knows = method("thaumcraft.api.capabilities.ThaumcraftCapabilities", "knowsResearch",
                EntityPlayer.class, String[].class);
        return guarded("thaumcraft", context -> (boolean) knows.invoke(null, context.getPlayer(), research));
    }

    private static TradeCondition readDifficulty(JsonElement value)
    {
        Range range = ConditionValues.range(value);
        Method getDifficulty = method("net.silentchaos512.scalinghealth.api.ScalingHealthAPI", "getPlayerDifficulty",
                EntityPlayer.class);
        return guarded("scalinghealth", context ->
                range.contains(((Number) getDifficulty.invoke(null, context.getPlayer())).doubleValue()));
    }

    /** Skill names with the level each has to be at. */
    private static TradeCondition readSkills(JsonElement value)
    {
        if (!value.isJsonObject())
        {
            throw new JsonParseException("expected skills with a level each, such as {\"mining\": 5}, not " + value);
        }
        IForgeRegistry<?> skills;
        try
        {
            skills = (IForgeRegistry<?>) type("codersafterdark.reskillable.api.ReskillableRegistries").getField("SKILLS").get(null);
        }
        catch (ReflectiveOperationException e)
        {
            throw new JsonParseException("this version of Reskillable is not supported", e);
        }
        Map<Object, Range> levels = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : value.getAsJsonObject().entrySet())
        {
            String name = entry.getKey();
            Object skill = skills.getValue(name.contains(":") ? new ResourceLocation(name) : new ResourceLocation("reskillable", name));
            if (skill == null)
            {
                throw new JsonParseException("\"" + name + "\" is not one of " + skills.getKeys());
            }
            levels.put(skill, ConditionValues.range(entry.getValue()));
        }
        String api = "codersafterdark.reskillable.api.";
        Method getData = method(api + "data.PlayerDataHandler", "get", EntityPlayer.class);
        Method getSkill = method(api + "data.PlayerData", "getSkillInfo", type(api + "skill.Skill"));
        Method getLevel = method(api + "data.PlayerSkillInfo", "getLevel");
        return guarded("reskillable", context ->
        {
            Object data = getData.invoke(null, context.getPlayer());
            for (Map.Entry<Object, Range> entry : levels.entrySet())
            {
                if (!entry.getValue().contains((int) getLevel.invoke(getSkill.invoke(data, entry.getKey()))))
                {
                    return false;
                }
            }
            return true;
        });
    }

    /** A mod that fails to answer keeps the trade locked, and is named in the log once. */
    private static TradeCondition guarded(String modId, Question question)
    {
        return context ->
        {
            try
            {
                return question.ask(context);
            }
            catch (ReflectiveOperationException | RuntimeException | LinkageError e)
            {
                if (FAILED.add(modId))
                {
                    Constants.LOG.error("Goblin trades that depend on {} stay locked, it could not be asked", modId, e);
                }
                return false;
            }
        };
    }

    private static Class<?> type(String name)
    {
        try
        {
            return Class.forName(name);
        }
        catch (ClassNotFoundException | LinkageError e)
        {
            throw new JsonParseException("the installed version of the mod is not supported, it has no " + name, e);
        }
    }

    private static Method method(String owner, String name, Class<?>... parameters)
    {
        try
        {
            return type(owner).getMethod(name, parameters);
        }
        catch (NoSuchMethodException | LinkageError e)
        {
            throw new JsonParseException("the installed version of the mod is not supported, it has no " + owner + "." + name, e);
        }
    }

    private static String lowerCase(Object constant)
    {
        return constant == null ? "" : ((Enum<?>) constant).name().toLowerCase(Locale.ROOT);
    }
}
