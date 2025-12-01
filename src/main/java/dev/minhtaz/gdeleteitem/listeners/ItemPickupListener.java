package dev.minhtaz.gdeleteitem.listeners;

import dev.minhtaz.gdeleteitem.GDeleteItem;
import dev.minhtaz.gdeleteitem.utils.ConfigManager;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

public class ItemPickupListener implements Listener {
    
    private final GDeleteItem plugin;
    private final ConfigManager configManager;
    
    public ItemPickupListener(GDeleteItem plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }
    
    @EventHandler
    public void onPlayerPickupItem(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getEntity();
        
        // Check bypass
        if (configManager.hasBypassPermission(player)) {
            return;
        }
        
        ItemStack item = event.getItem().getItemStack();
        
        if (checkAndRemoveBannedItem(player, item)) {
            event.setCancelled(true);
            event.getItem().remove();
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        
        if (configManager.hasBypassPermission(player)) {
            return;
        }
        
        ItemStack currentItem = event.getCurrentItem();
        ItemStack cursorItem = event.getCursor();
        
        if (currentItem != null && checkAndRemoveBannedItem(player, currentItem)) {
            event.setCurrentItem(null);
            event.setCancelled(true);
        }
        
        if (cursorItem != null && checkAndRemoveBannedItem(player, cursorItem)) {
            event.setCursor(null);
            event.setCancelled(true);
        }
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        
        if (item != null && checkAndRemoveBannedItem(player, item)) {
            event.setCancelled(true);
            player.getInventory().setItemInMainHand(null);
        }
    }
    
    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack newItem = player.getInventory().getItem(event.getNewSlot());
        
        if (newItem != null && checkAndRemoveBannedItem(player, newItem)) {
            player.getInventory().setItem(event.getNewSlot(), null);
        }
    }
    
    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        
        Player player = (Player) event.getPlayer();
        checkInventoryForBannedItems(player);
    }
    
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        
        Player player = (Player) event.getPlayer();
        checkInventoryForBannedItems(player);
    }
    
    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
        
        if (checkAndRemoveBannedItem(player, item)) {
            event.setCancelled(true);
            event.getItemDrop().remove();
        }
    }
    
    @EventHandler
    public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        ItemStack mainHand = event.getMainHandItem();
        ItemStack offHand = event.getOffHandItem();
        
        boolean mainHandBanned = mainHand != null && configManager.isItemBanned(mainHand.getType());
        boolean offHandBanned = offHand != null && configManager.isItemBanned(offHand.getType());
        
        if (mainHandBanned || offHandBanned) {
            event.setCancelled(true);
            
            if (mainHandBanned) {
                checkAndRemoveBannedItem(player, mainHand);
            }
            if (offHandBanned) {
                checkAndRemoveBannedItem(player, offHand);
            }
        }
    }
    
    @EventHandler
    public void onCraftItem(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        ItemStack result = event.getRecipe().getResult();
        
        if (result != null && configManager.isItemBanned(result.getType())) {
            event.setCancelled(true);
            player.sendMessage("§cKhông thể craft item bị cấm!");
        }
    }
    
    @EventHandler
    public void onPrepareItemCraft(PrepareItemCraftEvent event) {
        if (!(event.getView().getPlayer() instanceof Player)) return;
        
        Player player = (Player) event.getView().getPlayer();
        ItemStack result = event.getInventory().getResult();
        
        if (result != null && configManager.isItemBanned(result.getType())) {
            event.getInventory().setResult(null);
        }
    }
    
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemInHand();
        
        if (item != null && checkAndRemoveBannedItem(player, item)) {
            event.setCancelled(true);
        }
    }
    
    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        if (item != null && checkAndRemoveBannedItem(player, item)) {
            event.setCancelled(true);
        }
    }
    
    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        ItemStack cursor = event.getOldCursor();
        
        if (cursor != null && configManager.isItemBanned(cursor.getType())) {
            event.setCancelled(true);
            player.setItemOnCursor(null);
            checkAndRemoveBannedItem(player, cursor);
        }
    }
    
    private void checkInventoryForBannedItems(Player player) {
        ItemStack[] contents = player.getInventory().getContents();
        boolean foundBanned = false;
        
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item != null && configManager.isItemBanned(item.getType())) {
                player.getInventory().setItem(i, null);
                foundBanned = true;
                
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
                    plugin.getLogger().info("Đã xóa " + item.getType() + " khỏi inventory của " + player.getName());
                }
            }
        }
    }
    
    private boolean checkAndRemoveBannedItem(Player player, ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        
        // Check bypass
        if (configManager.hasBypassPermission(player)) {
            return false;
        }
        
        Material itemType = item.getType();
        
        if (configManager.isItemBanned(itemType)) {
            player.getInventory().remove(itemType);
            player.updateInventory();
            
            if (player.getInventory().getItemInMainHand().getType() == itemType) {
                player.getInventory().setItemInMainHand(null);
            }
            if (player.getInventory().getItemInOffHand().getType() == itemType) {
                player.getInventory().setItemInOffHand(null);
            }
            
            // Gửi thông báo
            String itemName = itemType.name().replace("_", " ");
            String message = configManager.getItemRemovedMessage(itemName);
            player.sendMessage(message.replace("&", "§"));
            
            // Phát sound effect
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
                plugin.getLogger().info("Đã xóa toàn bộ " + itemType + " khỏi inventory của " + player.getName());
            }
            
            return true;
        }
        
        return false;
    }
}