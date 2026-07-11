package com.zxcendox.villagertalk.data;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.*;

public class VillagerTrade {
    public static Map<String, List<TradeItem>> getTradesForProfession(String profession, int trustLevel) {
        Map<String, List<TradeItem>> trades = new HashMap<>();
        
        trades.put("farmer", Arrays.asList(
            new TradeItem(Items.WHEAT, 16, 2, Items.EMERALD, 1),
            new TradeItem(Items.POTATO, 16, 2, Items.EMERALD, 1),
            new TradeItem(Items.CARROT, 16, 2, Items.EMERALD, 1),
            new TradeItem(Items.BREAD, 8, 1, Items.EMERALD, 1)
        ));
        
        trades.put("fletcher", Arrays.asList(
            new TradeItem(Items.ARROW, 16, 1, Items.EMERALD, 1),
            new TradeItem(Items.BOW, 1, 1, Items.EMERALD, 3)
        ));
        
        trades.put("armorer", Arrays.asList(
            new TradeItem(Items.IRON_INGOT, 8, 1, Items.EMERALD, 1),
            new TradeItem(Items.IRON_CHESTPLATE, 1, 1, Items.EMERALD, 5)
        ));
        
        trades.put("librarian", Arrays.asList(
            new TradeItem(Items.BOOK, 4, 1, Items.EMERALD, 2),
            new TradeItem(Items.BOOKSHELF, 1, 1, Items.EMERALD, 4)
        ));
        
        return trades;
    }
    
    public static class TradeItem {
        public ItemStack sellItem;
        public int sellCount;
        public int buyCount;
        public ItemStack buyItem;
        public int basePrice;
        
        public TradeItem(net.minecraft.world.item.Item sellItem, int sellCount, int buyCount, net.minecraft.world.item.Item buyItem, int basePrice) {
            this.sellItem = new ItemStack(sellItem);
            this.sellCount = sellCount;
            this.buyItem = new ItemStack(buyItem);
            this.buyCount = buyCount;
            this.basePrice = basePrice;
        }
    }
}