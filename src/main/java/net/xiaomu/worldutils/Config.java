package net.xiaomu.worldutils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.GameMode;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;

public class Config {
    public String configName;
    public String parentName;
    public boolean antiWorldEdit = false;
    public boolean antiPvp = false;
    public boolean antiPlayerEnter = false;
    public boolean antiExplosion = false;
    public boolean antiBlockInteraction = false;
    public boolean antiAttackEntity = false;
    public boolean antiEntityInteraction = false;
    public boolean antiPickupDropItems = false;
    public boolean antiUseItem = false;
    public boolean cancelPlayerCollision = false;
    public String worldEnterFallback = "world";
    public GameMode worldGamemode = null;
    public boolean forceWorldGamemode = false;

    public final Component default_message = MiniMessage.miniMessage().deserialize(ConfigManager.getPluginPrefix() + " <red>你没有权限执行此操作.</red>");

    public Map<String, Component> messages = new HashMap<>();
    
    // 进入世界消息
    public int enterDuration = 1;
    public String enterActionBar = "";
    public String enterChatMessage = "";
    public String enterTitle = "";
    public String enterSubtitle = "";

    public Config(String configName, ConfigurationSection section, Map<String, ConfigurationSection> allSections) {
        this.configName = configName;

        if (section == null) {
            // 默认所有保护为false
            return;
        }

        if (!"default".equals(configName)) {
            // 确定父配置
            Config parentConfig = null;
            String parentName = section.getString("parent");


            if (parentName != null) {
                // 指定了parent
                if (allSections.containsKey(parentName)) {
                    parentConfig = new Config(parentName, allSections.get(parentName), allSections);
                }
                // 如果parent不存在，则不继承任何配置（保持默认false）
            } else {
                // 没有指定parent且不是default，默认继承default
                parentConfig = new Config("default", allSections.get("default"), allSections);
            }

            // 继承父配置
            if (parentConfig != null) {
                this.parentName = parentConfig.configName;
                this.antiWorldEdit = parentConfig.antiWorldEdit;
                this.antiPvp = parentConfig.antiPvp;
                this.antiPlayerEnter = parentConfig.antiPlayerEnter;
                this.antiExplosion = parentConfig.antiExplosion;
                this.antiBlockInteraction = parentConfig.antiBlockInteraction;
                this.antiAttackEntity = parentConfig.antiAttackEntity;
                this.antiEntityInteraction = parentConfig.antiEntityInteraction;
                this.antiPickupDropItems = parentConfig.antiPickupDropItems;
                this.antiUseItem = parentConfig.antiUseItem;
                this.cancelPlayerCollision = parentConfig.cancelPlayerCollision;
                this.worldEnterFallback = parentConfig.worldEnterFallback;
                this.worldGamemode = parentConfig.worldGamemode;
                this.forceWorldGamemode = parentConfig.forceWorldGamemode;
                this.messages.putAll(parentConfig.messages);
                this.enterActionBar = parentConfig.enterActionBar;
                this.enterChatMessage = parentConfig.enterChatMessage;
                this.enterTitle = parentConfig.enterTitle;
                this.enterSubtitle = parentConfig.enterSubtitle;
            }
        }
        
        // 应用当前配置的覆盖
        if (section.contains("anti-world-edit")) {
            this.antiWorldEdit = section.getBoolean("anti-world-edit");
        }
        if (section.contains("anti-pvp")) {
            this.antiPvp = section.getBoolean("anti-pvp");
        }
        if (section.contains("anti-player-enter")) {
            this.antiPlayerEnter = section.getBoolean("anti-player-enter");
        }
        if (section.contains("anti-explosion")) {
            this.antiExplosion = section.getBoolean("anti-explosion");
        }
        if (section.contains("anti-block-interaction")) {
            this.antiBlockInteraction = section.getBoolean("anti-block-interaction");
        }
        if (section.contains("anti-use-item")) {
            this.antiUseItem = section.getBoolean("anti-use-item");
        }
        if (section.contains("anti-attack-entity")) {
            this.antiAttackEntity = section.getBoolean("anti-attack-entity");
        }
        if (section.contains("anti-entity-interaction")) {
            this.antiEntityInteraction = section.getBoolean("anti-entity-interaction");
        }
        if (section.contains("anti-pickup-drop-items")) {
            this.antiPickupDropItems = section.getBoolean("anti-pickup-drop-items");
        }
        if (section.contains("cancel-player-collision")) {
            this.cancelPlayerCollision = section.getBoolean("cancel-player-collision");
        }
        if (section.contains("world-enter-fallback")) {
            this.worldEnterFallback = section.getString("world-enter-fallback");
        }
        if (section.contains("world-gamemode")) {
            String gamemodeString = section.getString("world-gamemode");

            if (!gamemodeString.isEmpty()) {
                this.worldGamemode = GameMode.valueOf(gamemodeString.toUpperCase());
            } else {
                this.worldGamemode = null;
            }
        }
        if (section.contains("force-world-gamemode")) {
            this.forceWorldGamemode = section.getBoolean("force-world-gamemode");
        }
        
        // 处理进入世界消息
        ConfigurationSection enterMessageSection = section.getConfigurationSection("enter-message");
        if (enterMessageSection != null) {
            if (enterMessageSection.contains("duration")) {
                this.enterDuration = enterMessageSection.getInt("duration");
            }
            if (enterMessageSection.contains("action-bar")) {
                this.enterActionBar = enterMessageSection.getString("action-bar");
            }
            if (enterMessageSection.contains("chat-message")) {
                this.enterChatMessage = enterMessageSection.getString("chat-message");
            }
            if (enterMessageSection.contains("title")) {
                String titleString = enterMessageSection.getString("title");
                if (titleString != null && titleString.contains("\n")) {
                    String[] parts = titleString.split("\n", 2);
                    this.enterTitle = parts[0];
                    this.enterSubtitle = parts[1];
                } else {
                    this.enterTitle = titleString;
                }
            }
        }
        
        // 处理消息
        ConfigurationSection messageSection = section.getConfigurationSection("messages");
        if (messageSection != null) {
            for (String key : messageSection.getKeys(false)) {
                String message = messageSection.getString(key);
                if (message != null) {
                    if (message.isEmpty()) {
                        this.messages.put(key, null);
                        continue;
                    }

                    // 替换 {plugin-prefix} 占位符
                    message = message.replace("{plugin-prefix}", ConfigManager.getPluginPrefix());
                    this.messages.put(key, MiniMessage.miniMessage().deserialize(message));
                }
            }
        }
    }

    public boolean isProtectionEnabled(String protectionType) {
        switch (protectionType) {
            case "anti-world-edit": return antiWorldEdit;
            case "anti-pvp": return antiPvp;
            case "anti-player-enter": return antiPlayerEnter;
            case "anti-explosion": return antiExplosion;
            case "anti-block-interaction": return antiBlockInteraction;
            case "anti-attack-entity": return antiAttackEntity;
            case "anti-entity-interaction": return antiEntityInteraction;
            case "anti-pickup-drop-items": return antiPickupDropItems;
            case "anti-use-item": return antiUseItem;
            default: return false;
        }
    }

    public Component getProtectionMessage(String protectionType) {
        return messages.getOrDefault(protectionType, default_message);
    }
}