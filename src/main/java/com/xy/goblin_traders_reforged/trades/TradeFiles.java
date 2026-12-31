package com.xy.goblin_traders_reforged.trades;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.xy.goblin_traders_reforged.Constants;
import net.minecraft.util.ResourceLocation;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * The trade files in the config folder, one per trader and rarity. The game reads these. A file that is not there is
 * first written with the trades the mod comes with.
 */
final class TradeFiles
{
    private static final Gson GSON = new GsonBuilder().create();
    private static final String BUILT_IN = "/assets/goblin_traders_reforged/trades/";
    private static final String GUIDE = "TRADES.md";
    private static final String NO_TRADES = "{\n  \"trades\": []\n}\n";

    private final File folder;

    TradeFiles(File folder)
    {
        this.folder = folder;
    }

    /** The name of a file inside the folder. */
    static String name(ResourceLocation trader, TradeRarity rarity)
    {
        return trader.getPath() + "/" + rarity.getKey() + ".json";
    }

    JsonObject read(String name)
    {
        File file = new File(this.folder, name);
        try
        {
            if (!file.exists())
            {
                write(file, BUILT_IN + name);
            }
            try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8))
            {
                JsonObject object = GSON.fromJson(reader, JsonObject.class);
                if (object == null)
                {
                    throw new JsonParseException("the file is empty, write {\"trades\": []} for no trades");
                }
                return object;
            }
        }
        catch (IOException e)
        {
            throw new JsonParseException("the file cannot be read or written: " + e, e);
        }
    }

    /** Puts the guide that belongs to this version next to the trades. */
    void writeGuide()
    {
        File file = new File(this.folder, GUIDE);
        try
        {
            write(file, BUILT_IN + GUIDE);
        }
        catch (IOException e)
        {
            Constants.LOG.warn("Failed to write {}", file, e);
        }
    }

    private static void write(File file, String resource) throws IOException
    {
        Files.createDirectories(file.getParentFile().toPath());
        try (InputStream stream = TradeFiles.class.getResourceAsStream(resource))
        {
            if (stream == null)
            {
                Files.write(file.toPath(), NO_TRADES.getBytes(StandardCharsets.UTF_8));
            }
            else
            {
                Files.copy(stream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}
