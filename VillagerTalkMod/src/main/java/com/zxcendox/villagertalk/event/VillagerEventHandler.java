package com.zxcendox.villagertalk.event;

import com.zxcendox.villagertalk.VillagerTalkMod;
import com.zxcendox.villagertalk.config.ModConfig;
import com.zxcendox.villagertalk.data.*;
import com.zxcendox.villagertalk.gui.VillagerConfigScreen;
import com.zxcendox.villagertalk.gui.VillagerDialogScreen;
import com.zxcendox.villagertalk.network.DialogOpenPacket;
import com.zxcendox.villagertalk.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class VillagerEventHandler {
    public static final Map<UUID, String> villagerNames = new HashMap<>();
    public static final Map<UUID, List<String>> villagerMemory = new HashMap<>();
    public static final Map<UUID, VillagerPersonality> villagerPersonalities = new HashMap<>();
    public static final Map<UUID, VillagerTrust> villagerTrust = new HashMap<>();
    public static final Map<UUID, VillagerAdvice> villagerAdvice = new HashMap<>();
    public static final Map<UUID, UUID> followingVillagers = new HashMap<>();
    public static final Map<UUID, BlockPos> villagerDestinations = new HashMap<>();
    
    private int tickCounter = 0;

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.side != LogicalSide.CLIENT || event.phase != TickEvent.Phase.END) return;
        
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        
        tickCounter++;
        if (tickCounter % 10 != 0) return;
        
        int radius = ModConfig.DIALOG_RADIUS.get();
        AABB bounds = new AABB(
            player.getX() - radius, player.getY() - radius, player.getZ() - radius,
            player.getX() + radius, player.getY() + radius, player.getZ() + radius
        );
        
        for (Entity entity : player.level().getEntities(player, bounds, e -> e instanceof Villager)) {
            Villager villager = (Villager) entity;
            UUID id = villager.getUUID();
            
            if (!villagerNames.containsKey(id)) {
                villagerNames.put(id, generateVillagerName(villager));
            }
            if (!villagerMemory.containsKey(id)) {
                villagerMemory.put(id, new ArrayList<>());
                villagerMemory.get(id).add("[Житель] Привет, путник! О чём хочешь поговорить?");
            }
            if (!villagerPersonalities.containsKey(id)) {
                villagerPersonalities.put(id, new VillagerPersonality());
            }
            if (!villagerTrust.containsKey(id)) {
                villagerTrust.put(id, new VillagerTrust());
            }
            if (!villagerAdvice.containsKey(id)) {
                villagerAdvice.put(id, new VillagerAdvice());
            }
        }
        
        // Следование за игроком
        for (Map.Entry<UUID, UUID> entry : followingVillagers.entrySet()) {
            UUID villagerUUID = entry.getKey();
            UUID playerUUID = entry.getValue();
            if (!playerUUID.equals(player.getUUID())) continue;
            
            Entity entity = player.level().getEntity(villagerUUID);
            if (!(entity instanceof Villager villager)) {
                followingVillagers.remove(villagerUUID);
                continue;
            }
            
            double distance = villager.distanceTo(player);
            if (distance > 30) {
                villager.teleportTo(player.getX(), player.getY(), player.getZ());
            } else if (distance > 3) {
                double dx = player.getX() - villager.getX();
                double dz = player.getZ() - villager.getZ();
                double length = Math.sqrt(dx * dx + dz * dz);
                if (length > 0.1) {
                    double speed = 0.3;
                    villager.setDeltaMovement((dx / length) * speed, villager.getDeltaMovement().y, (dz / length) * speed);
                    float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                    villager.setYRot(yaw);
                    villager.setYBodyRot(yaw);
                }
            }
        }
        
        // Движение к деревне
        for (Map.Entry<UUID, BlockPos> entry : villagerDestinations.entrySet()) {
            UUID villagerUUID = entry.getKey();
            BlockPos targetPos = entry.getValue();
            Entity entity = player.level().getEntity(villagerUUID);
            if (!(entity instanceof Villager villager)) {
                villagerDestinations.remove(villagerUUID);
                continue;
            }
            
            double distance = villager.distanceToSqr(targetPos.getX(), targetPos.getY(), targetPos.getZ());
            if (distance < 4) {
                villagerDestinations.remove(villagerUUID);
            } else {
                double dx = targetPos.getX() - villager.getX();
                double dz = targetPos.getZ() - villager.getZ();
                double length = Math.sqrt(dx * dx + dz * dz);
                if (length > 0.1) {
                    double speed = 0.25;
                    villager.setDeltaMovement((dx / length) * speed, villager.getDeltaMovement().y, (dz / length) * speed);
                    float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                    villager.setYRot(yaw);
                    villager.setYBodyRot(yaw);
                }
            }
        }
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public void onRenderNameTag(RenderNameTagEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof Villager) {
            UUID id = entity.getUUID();
            if (villagerNames.containsKey(id)) {
                event.setContent(Component.literal(villagerNames.get(id)));
                event.setResult(RenderNameTagEvent.Result.ALLOW);
            }
        }
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public void onKeyInput(InputEvent.Key event) {
        if (event.getKey() == 79 && event.getAction() == GLFW.GLFW_PRESS) {
            boolean altDown = GLFW.glfwGetKey(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS ||
                              GLFW.glfwGetKey(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS;
            if (altDown) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.screen == null) {
                    mc.setScreen(new VillagerConfigScreen());
                } else if (mc.screen instanceof VillagerConfigScreen) {
                    mc.screen.onClose();
                }
            }
        }
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public void onMouseInput(InputEvent.MouseButton.Pre event) {
        if (event.getButton() == 1 && event.getAction() == GLFW.GLFW_PRESS) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen != null) return;
            
            boolean ctrlDown = GLFW.glfwGetKey(mc.getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS ||
                              GLFW.glfwGetKey(mc.getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
            
            if (ctrlDown) {
                HitResult hit = mc.hitResult;
                if (hit instanceof EntityHitResult entityHit) {
                    Entity target = entityHit.getEntity();
                    if (target instanceof Villager) {
                        NetworkHandler.CHANNEL.sendToServer(new DialogOpenPacket(target.getUUID()));
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    private String generateVillagerName(Villager villager) {
        Map<VillagerProfession, String[]> namesMap = new HashMap<>();
        namesMap.put(VillagerProfession.FARMER, new String[]{"Фермер Джон", "Агроном Пётр", "Огородник Илья"});
        namesMap.put(VillagerProfession.FLETCHER, new String[]{"Лучник Робин", "Стрелок Артур"});
        namesMap.put(VillagerProfession.FISHERMAN, new String[]{"Рыбак Коля", "Моряк Джек"});
        namesMap.put(VillagerProfession.SHEPHERD, new String[]{"Пастух Дмитрий", "Овцевод Андрей"});
        namesMap.put(VillagerProfession.BUTCHER, new String[]{"Мясник Иван", "Кулинар Сергей"});
        namesMap.put(VillagerProfession.LIBRARIAN, new String[]{"Библиотекарь Мэри", "Хранитель знаний Алексей"});
        namesMap.put(VillagerProfession.CARTOGRAPHER, new String[]{"Картограф Игорь", "Исследователь Максим"});
        namesMap.put(VillagerProfession.CLERIC, new String[]{"Жрец Алексий", "Священник Павел"});
        namesMap.put(VillagerProfession.ARMORER, new String[]{"Кузнец Генрих", "Бронник Василий"});
        namesMap.put(VillagerProfession.TOOLSMITH, new String[]{"Инструментальщик Пётр", "Механик Алексей"});
        namesMap.put(VillagerProfession.WEAPONSMITH, new String[]{"Оружейник Роман", "Мечник Борис"});
        namesMap.put(VillagerProfession.NITWIT, new String[]{"Простак Фома", "Чудак Никита"});
        
        String[] names = namesMap.getOrDefault(villager.getVillagerData().getProfession(), 
            new String[]{"Житель", "Селянин", "Деревенский"});
        return names[(int) (Math.random() * names.length)];
    }

    public static void addTrust(UUID villagerUUID, int points) {
        if (villagerTrust.containsKey(villagerUUID)) {
            villagerTrust.get(villagerUUID).addTrust(points);
        }
    }
}