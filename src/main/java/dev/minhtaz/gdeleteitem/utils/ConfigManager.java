package dev.minhtaz.gdeleteitem.utils;

import dev.minhtaz.gdeleteitem.GDeleteItem;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ConfigManager {
    
    private final GDeleteItem plugin;
    private Set<Material> bannedItems;
    private String itemRemovedMessage;
    private String reloadSuccessMessage;
    private String reloadErrorMessage;
    private boolean soundEnabled;
    private Sound soundEffect;
    private float soundVolume;
    private float soundPitch;
    private boolean debugMode;
    private boolean schedulerEnabled;
    private int schedulerInterval;
    private boolean checkOnJoin;
    private boolean opBypass;
    private boolean permissionBypass;
    private String bypassPermission;
    
    public ConfigManager(GDeleteItem plugin) {
        this.plugin = plugin;
        this.bannedItems = new HashSet<>();
    }
    
    public void loadConfig() {
        FileConfiguration config = plugin.getConfig();
        
        bannedItems.clear();
        List<String> bannedItemsList = config.getStringList("banned-items");
        
        for (String itemName : bannedItemsList) {
            try {
                Material material = Material.valueOf(itemName.toUpperCase());
                bannedItems.add(material);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Item không hợp lệ trong config: " + itemName);
            }
        }
        
        itemRemovedMessage = config.getString("messages.item-removed", "&c&l[⚠] &fItem &e%item% &fbị cấm đã bị xóa khỏi inventory!");
        reloadSuccessMessage = config.getString("messages.reload-success", "&a&l[✓] &fĐã reload config thành công!");
        reloadErrorMessage = config.getString("messages.reload-error", "&c&l[✗] &fCó lỗi khi reload config!");
        
        soundEnabled = config.getBoolean("sound.enabled", true);
        String soundName = config.getString("sound.sound", "ENTITY_VILLAGER_NO");
        soundVolume = (float) config.getDouble("sound.volume", 1.0);
        soundPitch = (float) config.getDouble("sound.pitch", 1.0);
        
        try {
            soundEffect = Sound.valueOf(soundName);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Sound không hợp lệ trong config: " + soundName);
            soundEffect = Sound.ENTITY_VILLAGER_NO;
        }
        
        debugMode = config.getBoolean("debug", false);
        
        schedulerEnabled = config.getBoolean("scheduler.enabled", true);
        schedulerInterval = config.getInt("scheduler.interval-seconds", 5);
        checkOnJoin = config.getBoolean("scheduler.check-on-join", true);
        
        opBypass = config.getBoolean("bypass.op", true);
        permissionBypass = config.getBoolean("bypass.permission", true);
        bypassPermission = config.getString("bypass.permission-node", "gdeleteitem.bypass");
        
        plugin.getLogger().info("Đã load " + bannedItems.size() + " item bị cấm!");
        plugin.getLogger().info("Scheduler: " + (schedulerEnabled ? "Bật" : "Tắt") + " (mỗi " + schedulerInterval + " giây)");
        plugin.getLogger().info("Bypass: OP=" + opBypass + ", Permission=" + permissionBypass + " (" + bypassPermission + ")");
    }
    
    public boolean isItemBanned(Material material) {
        return bannedItems.contains(material);
    }
    
    public String getItemRemovedMessage(String itemName) {
        return itemRemovedMessage.replace("%item%", itemName);
    }
    
    public String getReloadSuccessMessage() {
        return reloadSuccessMessage;
    }
    
    public String getReloadErrorMessage() {
        return reloadErrorMessage;
    }
    
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    public Sound getSoundEffect() {
        return soundEffect;
    }
    
    public float getSoundVolume() {
        return soundVolume;
    }
    
    public float getSoundPitch() {
        return soundPitch;
    }
    
    public boolean isDebugMode() {
        return debugMode;
    }
    
    public Set<Material> getBannedItems() {
        return new HashSet<>(bannedItems);
    }
    
    public boolean isSchedulerEnabled() {
        return schedulerEnabled;
    }
    
    public int getSchedulerInterval() {
        return schedulerInterval;
    }
    
    public boolean isCheckOnJoin() {
        return checkOnJoin;
    }
    
    public boolean isOpBypass() {
        return opBypass;
    }
    
    public boolean isPermissionBypass() {
        return permissionBypass;
    }
    
    public String getBypassPermission() {
        return bypassPermission;
    }
    
    public boolean hasBypassPermission(Player player) {
        if (opBypass && player.isOp()) {
            return true;
        }
        if (permissionBypass && player.hasPermission(bypassPermission)) {
            return true;
        }
        return false;
    }
    
    public void addBannedItem(Material material) {
        bannedItems.add(material);
    }
    
    public void removeBannedItem(Material material) {
        bannedItems.remove(material);
    }
    
    public void saveBannedItems() {
        List<String> bannedItemsList = new ArrayList<>();
        for (Material material : bannedItems) {
            bannedItemsList.add(material.name());
        }
        plugin.getConfig().set("banned-items", bannedItemsList);
        plugin.saveConfig();
    }
}