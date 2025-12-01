package dev.minhtaz.gdeleteitem.commands;

import dev.minhtaz.gdeleteitem.GDeleteItem;
import dev.minhtaz.gdeleteitem.utils.ConfigManager;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AdminCommandTabCompleter implements TabCompleter {
    
    private final GDeleteItem plugin;
    private final ConfigManager configManager;
    
    public AdminCommandTabCompleter(GDeleteItem plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("gdeleteitem.admin")) {
            return new ArrayList<>();
        }
        
        if (args.length == 1) {
            List<String> commands = Arrays.asList("add", "remove", "list", "reload");
            return StringUtil.copyPartialMatches(args[0], commands, new ArrayList<>());
        }
        
        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            
            switch (subCommand) {
                case "add":
                    return getMaterialSuggestions(args[1]);
                    
                case "remove":
                    return getBannedItemSuggestions(args[1]);
                    
                default:
                    return new ArrayList<>();
            }
        }
        
        return new ArrayList<>();
    }
    
    private List<String> getMaterialSuggestions(String partial) {
        return Arrays.stream(Material.values())
                .map(Material::name)
                .filter(name -> name.toLowerCase().startsWith(partial.toLowerCase()))
                .sorted()
                .limit(20)
                .collect(Collectors.toList());
    }
    
    private List<String> getBannedItemSuggestions(String partial) {
        Set<Material> bannedItems = configManager.getBannedItems();
        
        return bannedItems.stream()
                .map(Material::name)
                .filter(name -> name.toLowerCase().startsWith(partial.toLowerCase()))
                .sorted()
                .collect(Collectors.toList());
    }
}