package net.xiaomu.worldutils;

import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class ConfigManager {
    public static final Map<String, String> worldConfigs = new HashMap<>();
    public static final Map<String, Config> Configs = new HashMap<>();

    public static void reloadConfigs() {
        worldConfigs.clear();
        Configs.clear();
        ConfigurationSection configs = WorldUtils.getInstance().getConfig().getConfigurationSection("configs");
        ConfigurationSection worldConfig = WorldUtils.getInstance().getConfig().getConfigurationSection("world-config");

        // 收集所有配置段 allSections -> configName: ConfigurationSection
        Map<String, ConfigurationSection> allSections = new HashMap<>();
        for (String key : configs.getKeys(false)) {
            allSections.put(key, configs.getConfigurationSection(key));
        }

        if (!allSections.containsKey("default")) {
            throw new NoSuchFieldError("default section not found in configs");
        }

        // 创建所有配置，自动处理继承
        for (String configName : allSections.keySet()) {
            ConfigurationSection section = allSections.get(configName);
            Config config = new Config(configName, section, allSections);
            Configs.put(configName, config);
        }

        if (worldConfig != null) {
            for (String worldName : worldConfig.getKeys(false)) {
                String configName = worldConfig.getString(worldName);
                if ("disable".equals(configName)) {
                    worldConfigs.put(worldName, null);
                } else if (Configs.containsKey(configName)) {
                    worldConfigs.put(worldName, configName);
                }
            }
        }
    }

    public static Config getWorldConfig(String worldName) {
        if (worldConfigs.containsKey(worldName)) {
            return Configs.get(worldConfigs.get(worldName));
        }
        return Configs.get("default");
    }

    public static boolean hasBypassPermission(Player player, String worldName, String protectionType) {
        return player.hasPermission("wu.bypass." + worldName + "." + protectionType);
    }

    public static boolean shouldIntercept(Player player, String protectionType, String worldName) {
        Config config = getWorldConfig(worldName);

        // WU 已在该世界 disable
        if (config == null) {
            return false;
        }

        if (!config.isProtectionEnabled(protectionType)) {
            return false;
        }

        return !hasBypassPermission(player, worldName, protectionType);
    }

    public static boolean isDisabledOnIt(String worldName) {
        return getWorldConfig(worldName) == null;
    }

    public static boolean shouldIntercept(Player player, String protectionType) {
        String worldName = player.getWorld().getName();
        Config config = getWorldConfig(worldName);

        if (!config.isProtectionEnabled(protectionType)) {
            return false;
        }

        return !hasBypassPermission(player, worldName, protectionType);
    }

    public static String getPluginPrefix() {
        return WorldUtils.getInstance().getConfig().getString("plugin-prefix", "<shadow:#000000FF><gradient:#ff7300:#ff3c00><b>[WU]</b></gradient></shadow>");
    }

    public static Component getMessage(String worldName, String type) {
        return getWorldConfig(worldName).getProtectionMessage(type);
    }
}
