package dev.minhtaz.gdeleteitem.listeners;

import dev.minhtaz.gdeleteitem.GDeleteItem;
import dev.minhtaz.gdeleteitem.utils.ConfigManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerJoinListener implements Listener {
    
    private final GDeleteItem plugin;
    private final ConfigManager configManager;
    
    public PlayerJoinListener(GDeleteItem plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!configManager.isCheckOnJoin()) {
            return;
        }
        
        Player player = event.getPlayer();
        
        // Check bypass
        if (configManager.hasBypassPermission(player)) {
            return;
        }
        
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            checkPlayerInventory(player);
        }, 1L);
    }
    
    private void checkPlayerInventory(Player player) {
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
                        plugin.getLogger().warning("Lỗi khi phát sound effect: " + e.getMessage());
                    }
                }
                
                if (configManager.isDebugMode()) {
                    plugin.getLogger().info("Đã xóa " + item.getType() + " khỏi inventory của " + player.getName() + " (on join)");
                }
            }
        }
        
        // Kiểm tra armor slots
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
                        plugin.getLogger().warning("Lỗi khi phát sound effect: " + e.getMessage());
                    }
                }
                
                if (configManager.isDebugMode()) {
                    plugin.getLogger().info("Đã xóa " + armor.getType() + " khỏi armor của " + player.getName() + " (on join)");
                }
            }
        }
        
        if (armorChanged) {
            player.getInventory().setArmorContents(armorContents);
        }
        
        if (foundBanned) {
            plugin.getLogger().info("Đã xóa item bị cấm khỏi " + player.getName() + " khi vào server");
        }
    }
}