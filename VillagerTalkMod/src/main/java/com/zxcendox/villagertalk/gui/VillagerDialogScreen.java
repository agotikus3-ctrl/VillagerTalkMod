package com.zxcendox.villagertalk.gui;

import com.zxcendox.villagertalk.data.*;
import com.zxcendox.villagertalk.event.VillagerEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;

import java.util.*;

public class VillagerDialogScreen extends Screen {
    private static final int WIDTH = 276;
    private static final int HEIGHT = 200;
    
    private final UUID villagerUUID;
    private EditBox messageInput;
    private Button sendButton;
    private Button closeButton;
    private Button storyButton;
    private Button tradeButton;
    
    private final List<String> dialogHistory;
    private int scrollOffset = 0;

    public VillagerDialogScreen(UUID villagerUUID) {
        super(Component.literal(""));
        this.villagerUUID = villagerUUID;
        
        if (VillagerEventHandler.villagerMemory.containsKey(villagerUUID)) {
            this.dialogHistory = VillagerEventHandler.villagerMemory.get(villagerUUID);
        } else {
            this.dialogHistory = new ArrayList<>();
            this.dialogHistory.add("[Житель] Привет, путник! О чём хочешь поговорить?");
            VillagerEventHandler.villagerMemory.put(villagerUUID, this.dialogHistory);
        }
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        
        messageInput = new EditBox(font, cx - 110, cy + 60, 180, 18, Component.literal("")) {
            @Override
            public void render(GuiGraphics g, int mx, int my, float pt) {
                g.fill(this.getX() - 2, this.getY() - 2, this.getX() + this.getWidth() + 2, this.getY() + this.getHeight() + 2, 0xCC000000);
                g.fill(this.getX() - 1, this.getY() - 1, this.getX() + this.getWidth() + 1, this.getY() + this.getHeight() + 1, 0xFF222222);
                super.render(g, mx, my, pt);
            }
        };
        messageInput.setMaxLength(200);
        messageInput.setResponder(t -> sendButton.active = !t.trim().isEmpty());
        messageInput.setTextColor(0xFFFFFF);
        addRenderableWidget(messageInput);
        
        sendButton = Button.builder(Component.literal("Отправить"), btn -> sendMessage())
            .bounds(cx + 80, cy + 60, 60, 18).build();
        addRenderableWidget(sendButton);
        
        closeButton = Button.builder(Component.literal("X"), btn -> onClose())
            .bounds(cx + 120, cy - 80, 18, 18).build();
        addRenderableWidget(closeButton);
        
        storyButton = Button.builder(Component.literal("📖 Расскажи историю"), btn -> tellStory())
            .bounds(cx - 120, cy + 85, 120, 18).build();
        addRenderableWidget(storyButton);
        
        tradeButton = Button.builder(Component.literal("🛒 Торговать"), btn -> openTrade())
            .bounds(cx + 10, cy + 85, 100, 18).build();
        addRenderableWidget(tradeButton);
        
        setInitialFocus(messageInput);
    }

    private void sendMessage() {
        String text = messageInput.getValue().trim();
        if (text.isEmpty()) return;
        
        dialogHistory.add("§a[Вы] §f" + text);
        
        String response = generateVillagerResponse(text);
        dialogHistory.add("§7[Житель] §f" + response);
        
        VillagerEventHandler.villagerMemory.put(villagerUUID, dialogHistory);
        
        int trustGain = 1 + (int)(Math.random() * 3);
        if (text.length() > 20) trustGain++;
        if (text.toLowerCase().contains("спасибо")) trustGain += 2;
        VillagerEventHandler.addTrust(villagerUUID, trustGain);
        
        messageInput.setValue("");
        scrollOffset = Math.max(0, dialogHistory.size() - 6);
    }

    private String generateVillagerResponse(String text) {
        String lower = text.toLowerCase().trim();
        
        // --- КОМАНДЫ ---
        if (lower.contains("пойдём") || lower.contains("следуй") || lower.contains("иди за мной")) {
            UUID playerUUID = Minecraft.getInstance().player.getUUID();
            if (VillagerEventHandler.isFollowing(villagerUUID, playerUUID)) {
                return "Я уже иду за тобой!";
            }
            VillagerTrust trust = VillagerEventHandler.villagerTrust.get(villagerUUID);
            if (trust == null || trust.getTrustPoints() < 41) {
                return "Я не пойду с тобой. Нужно доверие ≥ 41%";
            }
            VillagerEventHandler.startFollowing(villagerUUID, playerUUID);
            return "Хорошо, я пойду с тобой!";
        }
        if (lower.contains("стой") || lower.contains("останься")) {
            UUID playerUUID = Minecraft.getInstance().player.getUUID();
            VillagerEventHandler.stopFollowing(villagerUUID);
            VillagerEventHandler.villagerDestinations.remove(villagerUUID);
            return "Хорошо, я останусь здесь.";
        }
        if (lower.contains("вернись") || lower.contains("возвращайся") || lower.contains("иди домой") || lower.contains("в деревню")) {
            UUID playerUUID = Minecraft.getInstance().player.getUUID();
            if (!VillagerEventHandler.isFollowing(villagerUUID, playerUUID)) {
                return "Я и так дома.";
            }
            Entity entity = Minecraft.getInstance().level.getEntity(villagerUUID);
            if (entity != null) {
                BlockPos villagePos = VillagerEventHandler.findNearestVillage(entity);
                if (villagePos != null) {
                    VillagerEventHandler.stopFollowing(villagerUUID);
                    VillagerEventHandler.villagerDestinations.put(villagerUUID, villagePos);
                    return "Хорошо, я возвращаюсь в деревню.";
                }
                return "Я не вижу своей деревни...";
            }
        }
        
        // --- ЭМОЦИОНАЛЬНЫЙ АНАЛИЗ ---
        if (EmotionAnalyzer.isSad(lower)) {
            return getConsolationResponse();
        }
        if (EmotionAnalyzer.isCheerful(lower)) {
            return getJoyResponse();
        }
        if (EmotionAnalyzer.isCritic(lower)) {
            return getCriticResponse();
        }
        if (EmotionAnalyzer.isRegret(lower)) {
            return getRegretResponse();
        }
        if (isFunnyPhrase(lower)) {
            return getFunnyResponse(lower);
        }
        
        // --- АНАЛИЗ ТЕМЫ ---
        String topic = RussianLanguageAnalyzer.analyzeText(lower);
        if (topic == null) {
            return getFallbackResponse();
        }
        
        boolean isNegative = RussianLanguageAnalyzer.hasNegation(lower);
        boolean isQuestion = RussianLanguageAnalyzer.isQuestion(lower);
        boolean isExclamation = RussianLanguageAnalyzer.isExclamation(lower);
        boolean isStrong = lower.contains("!!!") || lower.contains("!!");
        
        String response = getResponseForTopic(topic);
        
        if (isStrong) response = response.toUpperCase() + "!!!";
        else if (isExclamation) response = response + "!";
        else if (isQuestion) {
            String[] endings = {"?", "..?", ", правда?"};
            response = response + endings[(int)(Math.random() * endings.length)];
        }
        if (isNegative) {
            String[] neg = {"Я понял, ты против. Не будем об этом.", "Ты не согласен? Ок."};
            response = neg[(int)(Math.random() * neg.length)];
        }
        
        // --- ХАРАКТЕР И НАСТРОЕНИЕ ---
        VillagerPersonality p = VillagerEventHandler.villagerPersonalities.get(villagerUUID);
        if (p != null) {
            response = p.getMoodPrefix() + response;
            if (p.getCharacter() == VillagerPersonality.Character.KIND) {
                String[] add = {" Ты мне нравишься!", " Рад тебя видеть!"};
                response += add[(int)(Math.random() * add.length)];
            } else if (p.getCharacter() == VillagerPersonality.Character.GRUMPY) {
                String[] add = {" Хватит болтать.", " Ну что ещё?"};
                response += add[(int)(Math.random() * add.length)];
            }
        }
        
        return response;
    }

    // --- ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ---
    private String getConsolationResponse() {
        String[] r = {"Мне жаль... Всё будет хорошо.", "Держись! Я верю в тебя.", "Не грусти. Я рядом."};
        return r[(int)(Math.random() * r.length)];
    }
    private String getJoyResponse() {
        String[] r = {"Ого! Я рад за тебя!", "Отлично! Молодец!", "Ты меня вдохновляешь!"};
        return r[(int)(Math.random() * r.length)];
    }
    private String getCriticResponse() {
        String[] r = {"Ну и ну... Неумно.", "Ай-яй-яй! Будь осторожнее.", "Бывает. Учись на ошибках."};
        return r[(int)(Math.random() * r.length)];
    }
    private String getRegretResponse() {
        String[] r = {"Да... Жаль.", "Понимаю твоё сожаление.", "Тяжело. Но ты держись."};
        return r[(int)(Math.random() * r.length)];
    }
    
    private boolean isFunnyPhrase(String text) {
        String[] funny = {"свинья летает", "крипер танцует", "дракон чай", "зомби поёт", "банан говорит"};
        for (String f : funny) if (text.contains(f)) return true;
        return false;
    }
    private String getFunnyResponse(String text) {
        if (text.contains("свинья") && text.contains("летает")) return "ХА-ХА-ХА! Свинья летает?! Ой, не могу!";
        if (text.contains("крипер") && text.contains("танцует")) return "Ха-ха! Крипер танцует? Шучу!";
        if (text.contains("дракон") && text.contains("чай")) return "Ха-ха! Дракон пьёт чай? Шучу-шучу!";
        String[] lol = {"ХА-ХА! Умора!", "Хи-хи-хи! Ты забавный!", "Ой, я смеюсь!"};
        return lol[(int)(Math.random() * lol.length)];
    }
    private String getFallbackResponse() {
        String[] f = {"Интересно... Расскажи ещё.", "Мудро сказано.", "Не каждый день такое услышишь."};
        return f[(int)(Math.random() * f.length)];
    }
    private String getResponseForTopic(String topic) {
        Map<String, String[]> responses = new HashMap<>();
        responses.put("приветствие", new String[]{"Приветствую, путник!", "Здравствуй! Рад видеть!", "О, новое лицо!"});
        responses.put("дела", new String[]{"Всё отлично!", "Неплохо.", "Лучше всех!"});
        responses.put("торговля", new String[]{"Заходи в лавку!", "Цена договорная.", "Есть алмазы и зелья!"});
        responses.put("помощь", new String[]{"Я помогу.", "Что тебе нужно?", "Совет — держись подальше от болот."});
        responses.put("страх", new String[]{"Здесь безопасно.", "Тьма — просто отсутствие света.", "Возьми факел!"});
        responses.put("еда", new String[]{"Есть свежий хлеб!", "Держи морковку!", "Пироги с капустой!"});
        responses.put("деревня", new String[]{"Наша деревня старше королевства.", "Колодец — самый глубокий."});
        responses.put("погода", new String[]{"Дождь — к урожаю.", "Солнце радует.", "Зимой сугробы выше головы!"});
        responses.put("юмор", new String[]{"Ха-ха! Забавно!", "Скелеты танцуют по ночам. Шучу!"});
        responses.put("прощание", new String[]{"Счастливого пути!", "До встречи!", "Удачи!"});
        responses.put("философия", new String[]{"Смысл — в самом пути.", "Мир большой, мы — маленькие."});
        responses.put("игровое", new String[]{"Алмазы — глубже 15 уровня.", "Незер — опасное место."});
        String[] r = responses.getOrDefault(topic, new String[]{"Я тебя понял."});
        return r[(int)(Math.random() * r.length)];
    }

    // --- ТОРГОВЛЯ ---
    private void openTrade() {
        String profession = getVillagerProfession();
        if (profession == null) { dialogHistory.add("[Житель] Я не торгую."); return; }
        VillagerTrust trust = VillagerEventHandler.villagerTrust.get(villagerUUID);
        int level = trust != null ? trust.getLevel().ordinal() : 0;
        List<VillagerTrade.TradeItem> trades = VillagerTrade.getTradesForProfession(profession, level)
            .getOrDefault(profession, new ArrayList<>());
        if (trades.isEmpty()) { dialogHistory.add("[Житель] У меня нет товаров."); return; }
        dialogHistory.add("[Житель] Вот что я могу предложить:");
        for (VillagerTrade.TradeItem t : trades) {
            String name = t.buyItem.getDisplayName().getString();
            int price = (int)(t.basePrice * (1 - level * 0.05));
            dialogHistory.add("§a" + name + "§f — " + price + " изумрудов");
        }
        dialogHistory.add("[Житель] Скажи \"куплю [название]\".");
        scrollOffset = Math.max(0, dialogHistory.size() - 6);
    }

    private String getVillagerProfession() {
        Entity e = Minecraft.getInstance().level.getEntity(villagerUUID);
        if (e instanceof Villager v) return v.getVillagerData().getProfession().toString().toLowerCase();
        return null;
    }

    // --- ИСТОРИИ ---
    private void tellStory() {
        String[] stories = {
            "Жил-был кузнец, который мог выковать меч, разрубающий камень.",
            "Давно здесь был лес. Пришёл дракон и выжег всё. Деревня выросла на пепле.",
            "Под старым колодцем — вход в древние шахты, полные золота и скелетов.",
            "Я видел Эндер-дракона и города в Небесах. Но дом — здесь.",
            "В церкви хранится книга на неизвестном языке. Кто прочтёт — узнает тайну мира."
        };
        String story = stories[(int)(Math.random() * stories.length)];
        dialogHistory.add("[Житель] " + story);
        scrollOffset = Math.max(0, dialogHistory.size() - 6);
    }

    // --- RENDER ---
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        int cx = width/2, cy = height/2;
        renderBackground(g);
        g.fill(cx - WIDTH/2, cy - HEIGHT/2, cx + WIDTH/2, cy + HEIGHT/2, 0xFF1A1A1A);
        g.fill(cx - WIDTH/2 - 2, cy - HEIGHT/2 - 2, cx + WIDTH/2 + 2, cy - HEIGHT/2, 0xFF8B8B8B);
        g.fill(cx - WIDTH/2 - 2, cy + HEIGHT/2, cx + WIDTH/2 + 2, cy + HEIGHT/2 + 2, 0xFF8B8B8B);
        g.fill(cx - WIDTH/2 - 2, cy - HEIGHT/2, cx - WIDTH/2, cy + HEIGHT/2, 0xFF8B8B8B);
        g.fill(cx + WIDTH/2, cy - HEIGHT/2, cx + WIDTH/2 + 2, cy + HEIGHT/2, 0xFF8B8B8B);
        g.fill(cx - WIDTH/2 + 3, cy - HEIGHT/2 + 3, cx + WIDTH/2 - 3, cy - HEIGHT/2 + 8, 0x66000000);
        g.drawCenteredString(font, "Диалог с жителем", cx, cy - 78, 0xFFFF55);
        g.drawCenteredString(font, "CTRL+ПКМ", cx, cy - 65, 0xAAAAAA);
        g.fill(cx - 120, cy - 55, cx + 120, cy - 53, 0xAA8B8B8B);
        
        // Полоса доверия
        VillagerTrust trust = VillagerEventHandler.villagerTrust.get(villagerUUID);
        if (trust != null) {
            int bw = 150, bh = 6, bx = cx - bw/2, by = cy - 48;
            g.fill(bx, by, bx + bw, by + bh, 0xFF333333);
            int filled = (int)(trust.getProgress() * bw);
            int color = 0xFF44DD44;
            if (trust.getLevel() == VillagerTrust.TrustLevel.STRANGER) color = 0xFF888888;
            else if (trust.getLevel() == VillagerTrust.TrustLevel.ACQUAINTANCE) color = 0xFF44AA44;
            else if (trust.getLevel() == VillagerTrust.TrustLevel.FRIEND) color = 0xFF44DD44;
            else if (trust.getLevel() == VillagerTrust.TrustLevel.GOOD_FRIEND) color = 0xFF44DDAA;
            else if (trust.getLevel() == VillagerTrust.TrustLevel.BEST_FRIEND) color = 0xFFFFAA00;
            g.fill(bx, by, bx + filled, by + bh, color);
            g.drawString(font, trust.getLevel().displayName + " (" + trust.getTrustPoints() + "%)", cx - 60, by - 12, 0xFFFFFF);
        }
        
        // История диалога
        int hTop = cy - 35, hBot = cy + 40, hLeft = cx - 120, hRight = cx + 120;
        g.fill(hLeft, hTop, hRight, hBot, 0xCCD2B48C);
        g.fill(hLeft - 1, hTop - 1, hRight + 1, hTop, 0xFF8B8B8B);
        g.fill(hLeft - 1, hBot, hRight + 1, hBot + 1, 0xFF8B8B8B);
        g.fill(hLeft - 1, hTop, hLeft, hBot, 0xFF8B8B8B);
        g.fill(hRight, hTop, hRight + 1, hBot, 0xFF8B8B8B);
        
        int yOffset = hTop + 4, maxLines = 6;
        int startIdx = Math.min(scrollOffset, Math.max(0, dialogHistory.size() - maxLines));
        for (int i = startIdx; i < Math.min(startIdx + maxLines, dialogHistory.size()); i++) {
            g.drawString(font, dialogHistory.get(i), hLeft + 4, yOffset, 0x332211);
            yOffset += 11;
        }
        
        super.render(g, mx, my, pt);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { Minecraft.getInstance().setScreen(null); }
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (keyCode == 256) { onClose(); return true; }
        if ((keyCode == 257 || keyCode == 335) && messageInput.isFocused()) {
            sendMessage();
            return true;
        }
        return false;
    }
}