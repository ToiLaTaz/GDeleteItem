package dev.minhtaz.gdeleteitem.commands;

import dev.minhtaz.gdeleteitem.GDeleteItem;
import dev.minhtaz.gdeleteitem.utils.ConfigManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Set;

public class AdminCommand implements CommandExecutor {
    
    private final GDeleteItem plugin;
    private final ConfigManager configManager;
    
    public AdminCommand(GDeleteItem plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("gdeleteitem.admin")) {
            sender.sendMessage(ChatColor.RED + "Bạn không có quyền sử dụng lệnh này!");
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "add":
                handleAdd(sender, args);
                break;
            case "remove":
                handleRemove(sender, args);
                break;
            case "list":
                handleList(sender);
                break;
            case "reload":
                handleReload(sender);
                break;
            default:
                sendHelp(sender);
                break;
        }
        
        return true;
    }
    
    private void handleAdd(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /gdeleteitem add <item>");
            return;
        }
        
        String itemName = args[1].toUpperCase();
        
        try {
            Material material = Material.valueOf(itemName);
            
            if (configManager.isItemBanned(material)) {
                String message = plugin.getConfig().getString("messages.admin.item-exists", "&e&l[!] &fItem &e%item% &fđã có trong danh sách!");
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message.replace("%item%", itemName)));
                return;
            }
            
            configManager.addBannedItem(material);
            configManager.saveBannedItems();
            
            String message = plugin.getConfig().getString("messages.admin.item-added", "&a&l[✓] &fĐã thêm &e%item% &fvào danh sách cấm!");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message.replace("%item%", itemName)));
            
            plugin.reloadPluginConfig();
            
        } catch (IllegalArgumentException e) {
            String message = plugin.getConfig().getString("messages.admin.invalid-item", "&c&l[✗] &fItem không hợp lệ: &e%item%");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message.replace("%item%", itemName)));
            sender.sendMessage(ChatColor.YELLOW + "Ví dụ: ELYTRA, TNT, SHULKER_BOX");
        }
    }
    
    private void handleRemove(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /gdeleteitem remove <item>");
            return;
        }
        
        String itemName = args[1].toUpperCase();
        
        try {
            Material material = Material.valueOf(itemName);
            
            if (!configManager.isItemBanned(material)) {
                String message = plugin.getConfig().getString("messages.admin.item-not-found", "&e&l[!] &fItem &e%item% &fkhông có trong danh sách!");
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message.replace("%item%", itemName)));
                return;
            }
            
            configManager.removeBannedItem(material);
            configManager.saveBannedItems();
            
            String message = plugin.getConfig().getString("messages.admin.item-removed", "&a&l[✓] &fĐã xóa &e%item% &fkhỏi danh sách cấm!");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message.replace("%item%", itemName)));
            
            plugin.reloadPluginConfig();
            
        } catch (IllegalArgumentException e) {
            String message = plugin.getConfig().getString("messages.admin.invalid-item", "&c&l[✗] &fItem không hợp lệ: &e%item%");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message.replace("%item%", itemName)));
        }
    }
    
    private void handleList(CommandSender sender) {
        Set<Material> bannedItems = configManager.getBannedItems();
        
        if (bannedItems.isEmpty()) {
            String message = plugin.getConfig().getString("messages.admin.list-empty", "&e&l[!] &fKhông có item nào bị cấm!");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return;
        }
        
        String header = plugin.getConfig().getString("messages.admin.list-header", "&6&l=== Danh sách item bị cấm ===");
        String totalMsg = plugin.getConfig().getString("messages.admin.list-total", "&7Tổng số: &f%count% &7item");
        
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', header));
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', totalMsg.replace("%count%", String.valueOf(bannedItems.size()))));
        sender.sendMessage("");
        
        StringBuilder items = new StringBuilder();
        int count = 0;
        
        for (Material material : bannedItems) {
            if (count > 0) items.append(ChatColor.WHITE + ", ");
            items.append(ChatColor.AQUA).append(material.name());
            count++;
            
            if (count % 5 == 0) {
                sender.sendMessage(items.toString());
                items = new StringBuilder();
            }
        }
        
        if (items.length() > 0) {
            sender.sendMessage(items.toString());
        }
        
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GRAY + "Dùng /gdeleteitem add <item> để thêm");
        sender.sendMessage(ChatColor.GRAY + "Dùng /gdeleteitem remove <item> để xóa");
    }
    
    private void handleReload(CommandSender sender) {
        try {
            plugin.reloadPluginConfig();
            String message = plugin.getConfig().getString("messages.reload-success", "&a&l[✓] &fĐã reload config thành công!");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            plugin.getLogger().info("Config đã được reload bởi " + sender.getName());
        } catch (Exception e) {
            String message = plugin.getConfig().getString("messages.reload-error", "&c&l[✗] &fCó lỗi khi reload config!");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            plugin.getLogger().severe("Lỗi khi reload config: " + e.getMessage());
        }
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "=== GDeleteItem Admin Commands ===");
        sender.sendMessage(ChatColor.YELLOW + "/gdeleteitem add <item> " + ChatColor.WHITE + "- Thêm item vào danh sách cấm");
        sender.sendMessage(ChatColor.YELLOW + "/gdeleteitem remove <item> " + ChatColor.WHITE + "- Xóa item khỏi danh sách cấm");
        sender.sendMessage(ChatColor.YELLOW + "/gdeleteitem list " + ChatColor.WHITE + "- Xem danh sách item bị cấm");
        sender.sendMessage(ChatColor.YELLOW + "/gdeleteitem reload " + ChatColor.WHITE + "- Reload config");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GRAY + "Ví dụ: /gdeleteitem add ELYTRA");
        sender.sendMessage(ChatColor.GRAY + "Permission: gdeleteitem.admin");
    }
}