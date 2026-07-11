package com.zxcendox.villagertalk.data;

public class VillagerPersonality {
    public enum Character {
        KIND, GRUMPY, JOKER, WISE, SHY, HOTHEADED
    }
    
    public enum Mood {
        HAPPY, NEUTRAL, SAD, ANGRY, SLEEPY, ENERGETIC
    }
    
    private Character character;
    private Mood mood;
    
    public VillagerPersonality() {
        this.character = Character.values()[(int) (Math.random() * Character.values().length)];
        this.mood = Mood.NEUTRAL;
    }
    
    public Character getCharacter() { return character; }
    public Mood getMood() { return mood; }
    public void setMood(Mood mood) { this.mood = mood; }
    public void setCharacter(Character character) { this.character = character; }
    
    public String getMoodPrefix() {
        switch (mood) {
            case HAPPY: return "§a[Счастлив] ";
            case SAD: return "§9[Грустный] ";
            case ANGRY: return "§c[Злой] ";
            case SLEEPY: return "§7[Сонный] ";
            case ENERGETIC: return "§6[Бодрый] ";
            default: return "";
        }
    }
}