package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;

public class ScoreboardExtractor implements Extractor {

    @Override
    public String getName() {
        return "scoreboard";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.world == null) return;

        Scoreboard scoreboard = client.world.getScoreboard();
        ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);

        if (objective != null) {
            JsonObject board = new JsonObject();
            board.addProperty("title", objective.getDisplayName().getString());

            JsonArray lines = new JsonArray();
            for (ScoreboardEntry entry : scoreboard.getScoreboardEntries(objective)) {
                String lineText = entry.display() != null ? entry.display().getString() : entry.owner();
                lines.add(lineText);
            }
            board.add("lines", lines);

            root.add(getName(), board);
        }
    }
}