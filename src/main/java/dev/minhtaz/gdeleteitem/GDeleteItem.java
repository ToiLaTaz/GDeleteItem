package dev.minhtaz.gdeleteitem;

import dev.minhtaz.gdeleteitem.commands.AdminCommand;
import dev.minhtaz.gdeleteitem.commands.AdminCommandTabCompleter;
import dev.minhtaz.gdeleteitem.commands.ReloadCommand;
import dev.minhtaz.gdeleteitem.listeners.ItemPickupListener;
import dev.minhtaz.gdeleteitem.listeners.PlayerJoinListener;
import dev.minhtaz.gdeleteitem.utils.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class GDeleteItem extends JavaPlugin {
    
    private static GDeleteItem instance;
    private ConfigManager configManager;
    private BukkitTask inventoryCheckTask;
    
    @Override
    public void onEnable() {
        instance = this;
        
        saveDefaultConfig();
        
        configManager = new ConfigManager(this);
        configManager.loadConfig();
        
        getServer().getPluginManager().registerEvents(new ItemPickupListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        
        getCommand("gdeleteitem").setExecutor(new AdminCommand(this));
        getCommand("gdeleteitem").setTabCompleter(new AdminCommandTabCompleter(this));
        
        startInventoryCheckTask();
        
        logStartupMessage(true);
    }
    
    @Override
    public void onDisable() {
        if (inventoryCheckTask != null) {
            inventoryCheckTask.cancel();
        }
        logStartupMessage(false);
    }
    
    public static GDeleteItem getInstance() {
        return instance;
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public void reloadPluginConfig() {
        reloadConfig();
        configManager.loadConfig();
    }
    
    private void startInventoryCheckTask() {
        if (!configManager.isSchedulerEnabled()) {
            getLogger().info("Scheduler đã bị tắt trong config");
            return;
        }
        
        int intervalTicks = configManager.getSchedulerInterval() * 20;
        inventoryCheckTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                checkPlayerInventory(player);
            }
        }, intervalTicks, intervalTicks);
        
        getLogger().info("Đã khởi động inventory check task (mỗi " + configManager.getSchedulerInterval() + " giây)");
    }
    
    private void checkPlayerInventory(Player player) {
        if (configManager.hasBypassPermission(player)) {
            return;
        }
        
        ItemStack[] contents = player.getInventory().getContents();
        boolean foundBanned = false;
        
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item != null && configManager.isItemBanned(item.getType())) {
                player.getInventory().setItem(i, null);
                foundBanned = true;
                
                player.updateInventory();
                
                String itemName = item.getType().name().replace("_", " ");
                String message = configManager.getItemRemovedMessage(itemName);
                player.sendMessage(message.replace("&", "§"));
                
                if (configManager.isSoundEnabled()) {
                    try {
                        player.playSound(
                            player.getLocation(),
                            configManager.getSoundEffect(),
                            configManager.getSoundVolume(),
                            configManager.getSoundPitch()
                        );
                    } catch (Exception e) {
                        getLogger().warning("Lỗi khi phát sound effect: " + e.getMessage());
                    }
                }
                
                if (configManager.isDebugMode()) {
                    getLogger().info("Đã xóa " + item.getType() + " khỏi inventory của " + player.getName() + " (scheduled task)");
                }
            }
        }
        
        ItemStack[] armorContents = player.getInventory().getArmorContents();
        boolean armorChanged = false;
        
        for (int i = 0; i < armorContents.length; i++) {
            ItemStack armor = armorContents[i];
            if (armor != null && configManager.isItemBanned(armor.getType())) {
                armorContents[i] = null;
                armorChanged = true;
                foundBanned = true;
                
                player.updateInventory();
                
                String itemName = armor.getType().name().replace("_", " ");
                String message = configManager.getItemRemovedMessage(itemName);
                player.sendMessage(message.replace("&", "§"));
                
                if (configManager.isSoundEnabled()) {
                    try {
                        player.playSound(
                            player.getLocation(),
                            configManager.getSoundEffect(),
                            configManager.getSoundVolume(),
                            configManager.getSoundPitch()
                        );
                    } catch (Exception e) {
                        getLogger().warning("Lỗi khi phát sound effect: " + e.getMessage());
                    }
                }
                
                if (configManager.isDebugMode()) {
                    getLogger().info("Đã xóa " + armor.getType() + " khỏi armor của " + player.getName() + " (scheduled task)");
                }
            }
        }
        
        if (armorChanged) {
            player.getInventory().setArmorContents(armorContents);
        }
    }
    
    private void logStartupMessage(boolean enable) {
        if (enable) {
            logWithColor("&a[GDeleteItem] Starting...");
            logWithColor("&e+----------------------------------------+");
            logWithColor("&e|                                        |");
            logWithColor("&e|      &bGDeleteItem v" + getDescription().getVersion() + "          &e|");
            logWithColor("&e|             &7by Minhtaz               &e|");
            logWithColor("&e|                                        |");
            logWithColor("&e|      &9Anti-Items Protection           &e|");
            logWithColor("&e|                                        |");
            logWithColor("&e+----------------------------------------+");
            logWithColor("&a[GDeleteItem] Plugin enabled successfully.");
            logWithColor("&a[GDeleteItem] Loaded " + configManager.getBannedItems().size() + " banned items.");
        } else {
            logWithColor("&c[GDeleteItem] Shutting down...");
            logWithColor("&c[GDeleteItem] Plugin disabled. Thank you for using GDeleteItem!");
        }
    }
    
    private void logWithColor(String msg) {
        this.getServer().getConsoleSender().sendMessage(colorize(msg));
    }
    
    public String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}