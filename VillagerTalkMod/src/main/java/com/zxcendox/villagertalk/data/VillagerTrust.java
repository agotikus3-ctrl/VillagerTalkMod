package com.zxcendox.villagertalk.data;

public class VillagerTrust {
    private int trustPoints = 0;
    private static final int MAX_TRUST = 100;
    
    public enum TrustLevel {
        STRANGER(0, "Незнакомец"),
        ACQUAINTANCE(21, "Знакомый"),
        FRIEND(41, "Друг"),
        GOOD_FRIEND(61, "Хороший друг"),
        BEST_FRIEND(81, "Лучший друг");
        
        public final int minPoints;
        public final String displayName;
        
        TrustLevel(int minPoints, String displayName) {
            this.minPoints = minPoints;
            this.displayName = displayName;
        }
    }
    
    public void addTrust(int points) {
        trustPoints = Math.min(MAX_TRUST, trustPoints + points);
    }
    
    public int getTrustPoints() { return trustPoints; }
    public TrustLevel getLevel() {
        for (TrustLevel level : TrustLevel.values()) {
            if (trustPoints >= level.minPoints) return level;
        }
        return TrustLevel.STRANGER;
    }
    public String getDisplay() { return getLevel().displayName; }
    public float getProgress() { return trustPoints / (float) MAX_TRUST; }
}