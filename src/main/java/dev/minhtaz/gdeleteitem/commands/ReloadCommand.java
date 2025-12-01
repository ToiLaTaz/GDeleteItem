package dev.minhtaz.gdeleteitem.commands;

import dev.minhtaz.gdeleteitem.GDeleteItem;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ReloadCommand implements CommandExecutor {
    
    private final GDeleteItem plugin;
    
    public ReloadCommand(GDeleteItem plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("gdeleteitem.admin")) {
                sender.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
                return true;
            }
            
            try {
                plugin.reloadPluginConfig();
                
                String message = plugin.getConfigManager().getReloadSuccessMessage();
                if (sender instanceof Player) {
                    sender.sendMessage(message.replace("&", "§"));
                } else {
                    sender.sendMessage("§aĐã reload config thành công!");
                }
                
                plugin.getLogger().info("Config đã được reload bởi " + sender.getName());
                
            } catch (Exception e) {
                String errorMessage = plugin.getConfigManager().getReloadErrorMessage();
                if (sender instanceof Player) {
                    sender.sendMessage(errorMessage.replace("&", "§"));
                } else {
                    sender.sendMessage("§cCó lỗi khi reload config!");
                }
                
                plugin.getLogger().severe("Lỗi khi reload config: " + e.getMessage());
                e.printStackTrace();
            }
            
            return true;
        }
        
        sendHelp(sender);
        return true;
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6§lGDeleteItem §f- §ePlugin Anti Items");
        sender.sendMessage("§7Cách dùng:");
        sender.sendMessage("§e/gdeleteitem reload §f- §7Reload lại config");
        sender.sendMessage("§eAliases: §f/gdi");
        sender.sendMessage("§6Dev: §fMinhtaz");
    }
}