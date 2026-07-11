package com.zxcendox.villagertalk.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ModConfig {
    public static final ForgeConfigSpec SPEC;
    public static ForgeConfigSpec.IntValue DIALOG_RADIUS;
    public static ForgeConfigSpec.IntValue TEXT_DISPLAY_SECONDS;
    public static ForgeConfigSpec.BooleanValue ENABLE_TRUST;
    public static ForgeConfigSpec.BooleanValue ENABLE_FOLLOWING;
    public static ForgeConfigSpec.BooleanValue ENABLE_TRADING;
    public static ForgeConfigSpec.BooleanValue ENABLE_STORIES;

    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.comment("VillagerTalk Mod Configuration");
        
        DIALOG_RADIUS = builder
            .comment("Radius in blocks to trigger dialog")
            .defineInRange("dialogRadius", 5, 1, 20);
        
        TEXT_DISPLAY_SECONDS = builder
            .comment("How long text stays visible")
            .defineInRange("textDisplaySeconds", 4, 1, 30);
        
        ENABLE_TRUST = builder
            .comment("Enable trust system")
            .define("enableTrust", true);
        
        ENABLE_FOLLOWING = builder
            .comment("Enable following system")
            .define("enableFollowing", true);
        
        ENABLE_TRADING = builder
            .comment("Enable trading system")
            .define("enableTrading", true);
        
        ENABLE_STORIES = builder
            .comment("Enable story mode")
            .define("enableStories", true);
        
        SPEC = builder.build();
    }
}