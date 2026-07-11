package com.zxcendox.villagertalk.data;

import com.zxcendox.villagertalk.VillagerTalkMod;
import com.zxcendox.villagertalk.event.VillagerEventHandler;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class VillagerDataManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DATA_FILE = Paths.get("config/villagertalk_data.json");
    
    private static class VillagerData {
        public String name;
        public List<String> memory;
        public String character;
        public String mood;
        public int trust;
        public List<String> advice;
        public List<String> usedAdvice;
        public boolean thanked;
        public int adviceCount;
    }
    
    public static void saveData() {
        try {
            Map<UUID, VillagerData> dataMap = new HashMap<>();
            for (UUID id : VillagerEventHandler.villagerNames.keySet()) {
                VillagerData data = new VillagerData();
                data.name = VillagerEventHandler.villagerNames.get(id);
                data.memory = VillagerEventHandler.villagerMemory.getOrDefault(id, new ArrayList<>());
                if (VillagerEventHandler.villagerPersonalities.containsKey(id)) {
                    var p = VillagerEventHandler.villagerPersonalities.get(id);
                    data.character = p.getCharacter().name();
                    data.mood = p.getMood().name();
                }
                if (VillagerEventHandler.villagerTrust.containsKey(id)) {
                    data.trust = VillagerEventHandler.villagerTrust.get(id).getTrustPoints();
                }
                if (VillagerEventHandler.villagerAdvice.containsKey(id)) {
                    var a = VillagerEventHandler.villagerAdvice.get(id);
                    data.advice = a.getGivenAdvice();
                    data.usedAdvice = a.getUsedAdvice();
                    data.thanked = a.hasThanked();
                    data.adviceCount = a.getAdviceCount();
                }
                dataMap.put(id, data);
            }
            Files.writeString(DATA_FILE, GSON.toJson(dataMap));
        } catch (IOException e) {
            VillagerTalkMod.LOGGER.error("Failed to save villager data", e);
        }
    }
    
    public static void loadData() {
        try {
            if (!Files.exists(DATA_FILE)) return;
            String json = Files.readString(DATA_FILE);
            Type type = new TypeToken<Map<UUID, VillagerData>>(){}.getType();
            Map<UUID, VillagerData> dataMap = GSON.fromJson(json, type);
            if (dataMap == null) return;
            for (Map.Entry<UUID, VillagerData> entry : dataMap.entrySet()) {
                UUID id = entry.getKey();
                VillagerData data = entry.getValue();
                VillagerEventHandler.villagerNames.put(id, data.name);
                VillagerEventHandler.villagerMemory.put(id, data.memory);
                if (data.character != null && data.mood != null) {
                    VillagerPersonality p = new VillagerPersonality();
                    p.setCharacter(VillagerPersonality.Character.valueOf(data.character));
                    p.setMood(VillagerPersonality.Mood.valueOf(data.mood));
                    VillagerEventHandler.villagerPersonalities.put(id, p);
                }
                if (data.trust > 0) {
                    VillagerTrust trust = new VillagerTrust();
                    for (int i = 0; i < data.trust; i++) trust.addTrust(1);
                    VillagerEventHandler.villagerTrust.put(id, trust);
                }
                if (data.advice != null && !data.advice.isEmpty()) {
                    VillagerAdvice advice = new VillagerAdvice();
                    VillagerEventHandler.villagerAdvice.put(id, advice);
                }
            }
        } catch (IOException e) {
            VillagerTalkMod.LOGGER.error("Failed to load villager data", e);
        }
    }
}