package net.xiaomu.worldutils.commands;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.xiaomu.worldutils.Config;
import net.xiaomu.worldutils.ConfigManager;
import net.xiaomu.worldutils.WorldUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class WUCommander implements CommandExecutor {

    public String getColoredTitle(String text) {
        return ConfigManager.getPluginPrefix() + " <gradient:#00CEFB:#AF8AFD><b>" + text + "</b></gradient>";
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize(getColoredTitle("WorldUtils 指令帮助")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>/wu status</gray> <white>- 查看设置总览</white>"));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>/wu status <world></gray> <white>- 查看某个世界的保护设置</white>"));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>/wu set-config <world> <protect_config/disable></gray> <white>- 设置世界使用的保护配置</white>"));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>/wu reload</gray> <white>- 重载配置文件</white>"));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>/wu version</gray> <white>- 显示插件版本</white>"));
    }
    
    private void sendStatus(CommandSender sender) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize(getColoredTitle("=== 世界设置总览 ===")));

        for (World world : Bukkit.getWorlds()) {
            String worldName = world.getName();
            String configName = "default";
            
            // 检查该世界是否有特定配置
            if (ConfigManager.worldConfigs.containsKey(worldName)) {
                String specificConfig = ConfigManager.worldConfigs.get(worldName);
                if (specificConfig == null) {
                    sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>" + worldName + ":</gray> <red>已在此世界禁用</red>"));
                    continue;
                } else {
                    configName = specificConfig;
                }
            }
            
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>" + worldName + ":</white> <green>使用配置 '" + configName + "'</green>"));
        }
    }
    
    private void sendWorldStatus(CommandSender sender, String worldName) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <red>此服务器上没有 '" + worldName + "' 世界，任何配置都未生效.</red>"));
            
            // 提供可用世界列表
            if (!Bukkit.getWorlds().isEmpty()) {
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>可用世界列表:</gray>"));
                for (World availableWorld : Bukkit.getWorlds()) {
                    sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>- " + availableWorld.getName() + "</white>"));
                }
            }
            return;
        }
        
        sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <gray>=== 世界 '" + worldName + "' 保护设置 ===</gray>"));
        
        String configName = "default";
        
        if (ConfigManager.worldConfigs.containsKey(worldName)) {
            configName = ConfigManager.worldConfigs.get(worldName);

            if (configName == null) {
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>保护状态:</gray> <red>已禁用</red>"));
                return;
            }
        }
        
        Config worldConfig = ConfigManager.Configs.get(configName);
        if (worldConfig == null) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>保护状态:</gray> <red>已禁用</red>"));
            return;
        }
        
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>配置文件:</gray> <green>" + worldConfig.configName + "</green>"));

        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>禁止编辑世界:</gray> " + (worldConfig.antiWorldEdit ? "<red>启用</red>" : "<green>禁用</green>")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>禁止PVP:</gray> " + (worldConfig.antiPvp ? "<red>启用</red>" : "<green>禁用</green>")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>禁止玩家进入:</gray> " + (worldConfig.antiPlayerEnter ? "<red>启用</red>" : "<green>禁用</green>")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>取消爆炸破坏:</gray> " + (worldConfig.antiExplosion ? "<red>启用</red>" : "<green>禁用</green>")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>禁止与方块交互:</gray> " + (worldConfig.antiBlockInteraction ? "<red>启用</red>" : "<green>禁用</green>")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>禁止攻击实体:</gray> " + (worldConfig.antiAttackEntity ? "<red>启用</red>" : "<green>禁用</green>")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>禁止与实体交互:</gray> " + (worldConfig.antiEntityInteraction ? "<red>启用</red>" : "<green>禁用</green>")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>禁止拿取/丢弃物品:</gray> " + (worldConfig.antiPickupDropItems ? "<red>启用</red>" : "<green>禁用</green>")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>禁止使用物品:</gray> " + (worldConfig.antiUseItem ? "<red>启用</red>" : "<green>禁用</green>")));
        
        // 显示独立游戏模式
        if (worldConfig.worldGamemode != null) {
            String gamemodeName = worldConfig.worldGamemode.name().toLowerCase();
            String forceText = worldConfig.forceWorldGamemode ? " <red>(Force)</red>" : "";
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>独立游戏模式:</gray> <green>" + gamemodeName + "</green>" + forceText));
        } else {
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>独立游戏模式:</gray> <green>禁用</green>"));
        }
    }
    
    private void reloadConfig(CommandSender sender) {
        try {
            WorldUtils.getInstance().reloadConfig();
            sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " 已重读并重载配置文件."));
        } catch (Exception e) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <red>配置文件重载失败: " + e.getMessage() + "</red>"));
        }
    }
    
    private void setWorldConfig(CommandSender sender, String worldName, String configName) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <red>此服务器上没有 '" + worldName + "' 世界.</red>"));
            
            // 提供可用世界列表
            if (!Bukkit.getWorlds().isEmpty()) {
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>可用世界列表:</gray>"));
                for (World availableWorld : Bukkit.getWorlds()) {
                    sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>- " + availableWorld.getName() + "</white>"));
                }
            }
            return;
        }

        // 防止有未应用的保存被覆盖
        WorldUtils.getInstance().reloadConfig();
        
        if (!"disable".equals(configName) && !ConfigManager.Configs.containsKey(configName)) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <red>保护配置 '" + configName + "' 不存在.</red>"));
            
            // 提供可用配置列表
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>可用配置列表:</gray>"));
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>- disable (禁用保护)</white>"));
            for (String availableConfig : ConfigManager.Configs.keySet()) {
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>- " + availableConfig + "</white>"));
            }
            return;
        }
        
        try {
            // 更新配置文件
            WorldUtils plugin = WorldUtils.getInstance();
            plugin.getConfig().set("world-config." + worldName, "disable".equals(configName) ? "disable" : configName);
            plugin.saveConfig();

            ConfigManager.reloadConfigs();
            
            // 发送成功消息
            if ("disable".equals(configName)) {
                sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <green>已禁用世界 '" + worldName + "' 的保护.</green>"));
            } else {
                sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <green>已将世界 '" + worldName + "' 的保护配置设置为 '" + configName + "'.</green>"));
            }
        } catch (Exception e) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <red>设置配置失败: " + e.getMessage() + "</red>"));
        }
    }
    
    private void sendVersion(CommandSender sender) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize(getColoredTitle("关于 WorldUtils 插件")));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>插件作者: <white><click:open_url:'https://github.com/xiaomu18/'>xiaomu18</click></white></gray>"));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>插件版本: <white>v" + WorldUtils.getInstance().getPluginMeta().getVersion() + "</white></gray>"));
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<gray>插件网站: <white><click:open_url:'https://github.com/StarCodeClub/WorldUtils'><u><hover:show_text:'点击打开'>https://github.com/StarCodeClub/WorldUtils</hover></u></click></white></gray>"));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("wu.admin")) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<gradient:#00CEFB:#AF8AFD><b>WorldUtils v" + WorldUtils.getInstance().getPluginMeta().getVersion() + "</b></gradient> by xiaomu18\n<red>你无权使用管理员命令</red>"));
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "help":
                sendHelp(sender);
                break;
                
            case "status":
                if (args.length == 1) {
                    sendStatus(sender);
                } else {
                    sendWorldStatus(sender, args[1]);
                }
                break;
                
            case "set-config":
                if (args.length != 3) {
                    sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <red>用法: /wu set-config <world> <protect_config/disable></red>"));
                    break;
                }
                setWorldConfig(sender, args[1], args[2]);
                break;
                
            case "reload":
                reloadConfig(sender);
                break;
                
            case "version":
                sendVersion(sender);
                break;
                
            default:
                sender.sendMessage(MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <red>未知命令. 使用 /wu help 查看帮助.</red>"));
                break;
        }
        
        return true;
    }
}
