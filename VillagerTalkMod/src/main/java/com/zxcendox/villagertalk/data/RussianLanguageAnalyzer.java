package com.zxcendox.villagertalk.data;

import java.util.*;

public class RussianLanguageAnalyzer {
    private static final Map<String, String> WORD_ROOTS = new HashMap<>();
    
    static {
        addRoot("привет", "привет");
        addRoot("здрав", "здоров");
        addRoot("добр", "добро");
        addRoot("дел", "дело");
        addRoot("жив", "жизнь");
        addRoot("куп", "купить");
        addRoot("прода", "продать");
        addRoot("торг", "торговать");
        addRoot("цен", "цена");
        addRoot("помог", "помочь");
        addRoot("страх", "страх");
        addRoot("ед", "еда");
        addRoot("хлеб", "хлеб");
        addRoot("голод", "голод");
        addRoot("дом", "дом");
        addRoot("деревн", "деревня");
        addRoot("дожд", "дождь");
        addRoot("солнц", "солнце");
        addRoot("смех", "смех");
        addRoot("шут", "шутка");
        addRoot("пок", "пока");
        addRoot("проща", "прощай");
        addRoot("смысл", "смысл");
        addRoot("алмаз", "алмаз");
        addRoot("пут", "путь");
        addRoot("ид", "идти");
    }
    
    private static void addRoot(String word, String root) {
        WORD_ROOTS.put(word, root);
    }
    
    public static String analyzeText(String text) {
        text = text.toLowerCase().trim().replaceAll("[^а-яё\\s]", " ");
        String[] words = text.split("\\s+");
        Map<String, Integer> scores = new HashMap<>();
        List<String> foundRoots = new ArrayList<>();
        
        for (String word : words) {
            if (word.length() < 2) continue;
            String root = findRoot(word);
            if (root != null) foundRoots.add(root);
        }
        
        if (foundRoots.isEmpty()) return null;
        
        for (String root : foundRoots) {
            if (root.equals("привет") || root.equals("здоров") || root.equals("добро")) {
                scores.put("приветствие", scores.getOrDefault("приветствие", 0) + 1);
            } else if (root.equals("дело") || root.equals("жизнь")) {
                scores.put("дела", scores.getOrDefault("дела", 0) + 1);
            } else if (root.equals("купить") || root.equals("продать") || root.equals("торговать") || root.equals("цена")) {
                scores.put("торговля", scores.getOrDefault("торговля", 0) + 1);
            } else if (root.equals("помочь")) {
                scores.put("помощь", scores.getOrDefault("помощь", 0) + 1);
            } else if (root.equals("страх")) {
                scores.put("страх", scores.getOrDefault("страх", 0) + 1);
            } else if (root.equals("еда") || root.equals("хлеб") || root.equals("голод")) {
                scores.put("еда", scores.getOrDefault("еда", 0) + 1);
            } else if (root.equals("дом") || root.equals("деревня")) {
                scores.put("деревня", scores.getOrDefault("деревня", 0) + 1);
            } else if (root.equals("дождь") || root.equals("солнце")) {
                scores.put("погода", scores.getOrDefault("погода", 0) + 1);
            } else if (root.equals("смех") || root.equals("шутка")) {
                scores.put("юмор", scores.getOrDefault("юмор", 0) + 1);
            } else if (root.equals("пока") || root.equals("прощай")) {
                scores.put("прощание", scores.getOrDefault("прощание", 0) + 1);
            } else if (root.equals("смысл")) {
                scores.put("философия", scores.getOrDefault("философия", 0) + 1);
            } else if (root.equals("алмаз")) {
                scores.put("игровое", scores.getOrDefault("игровое", 0) + 1);
            } else if (root.equals("путь") || root.equals("идти")) {
                scores.put("путешествие", scores.getOrDefault("путешествие", 0) + 1);
            }
        }
        
        String best = null;
        int max = 0;
        for (Map.Entry<String, Integer> e : scores.entrySet()) {
            if (e.getValue() > max) { max = e.getValue(); best = e.getKey(); }
        }
        return (max > 0) ? best : null;
    }
    
    private static String findRoot(String word) {
        if (WORD_ROOTS.containsKey(word)) return WORD_ROOTS.get(word);
        for (Map.Entry<String, String> e : WORD_ROOTS.entrySet()) {
            if (word.startsWith(e.getKey()) || e.getKey().startsWith(word)) {
                return e.getValue();
            }
        }
        return null;
    }
    
    public static boolean hasNegation(String text) {
        return text.contains("не ") || text.contains(" нет ") || text.contains("ни ");
    }
    
    public static boolean isQuestion(String text) {
        return text.contains("?") || text.contains("?") ||
               text.startsWith("кто") || text.startsWith("что") ||
               text.startsWith("где") || text.startsWith("когда") ||
               text.startsWith("почему") || text.startsWith("как");
    }
    
    public static boolean isExclamation(String text) {
        return text.contains("!");
    }
}