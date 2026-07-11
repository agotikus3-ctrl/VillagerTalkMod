package com.zxcendox.villagertalk.data;

import java.util.*;

public class VillagerAdvice {
    private final List<String> givenAdvice = new ArrayList<>();
    private final List<String> usedAdvice = new ArrayList<>();
    private boolean thanked = false;
    private int adviceCount = 0;
    
    public void giveAdvice(String advice) {
        givenAdvice.add(advice);
        adviceCount++;
    }
    
    public String getUnusedAdvice() {
        for (String adv : givenAdvice) {
            if (!usedAdvice.contains(adv)) {
                usedAdvice.add(adv);
                return adv;
            }
        }
        return null;
    }
    
    public boolean hasAdvice() { return !givenAdvice.isEmpty(); }
    public boolean hasUnusedAdvice() {
        for (String adv : givenAdvice) {
            if (!usedAdvice.contains(adv)) return true;
        }
        return false;
    }
    public boolean hasThanked() { return thanked; }
    public void setThanked() { thanked = true; }
    public int getAdviceCount() { return adviceCount; }
    public List<String> getGivenAdvice() { return givenAdvice; }
    public List<String> getUsedAdvice() { return usedAdvice; }
}