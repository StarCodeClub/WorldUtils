package net.xiaomu.worldutils.events;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import net.xiaomu.worldutils.Config;
import net.xiaomu.worldutils.ConfigManager;
import net.xiaomu.worldutils.WorldUtils;
import net.xiaomu.worldutils.utils.ActionBar;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerSystemEvents implements Listener {
    // Folia 多线程环境必须使用线程安全的集合
    public static final Map<UUID, String> playerLastWorld = new ConcurrentHashMap<>();
    
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        // 初始化 playerLastWorld
        playerLastWorld.put(player.getUniqueId(), worldName);

        // 修正玩家的位置
        checkPlayerLocation(player, worldName);
        // 修正玩家游戏模式
        checkPlayerGamemode(player, worldName);
        setPlayerCollision(player, worldName);
        sendEnterMessage(player, worldName);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // 从缓存中移除
        playerLastWorld.remove(player.getUniqueId());
    }
    
    // 此事件在 Folia 上无效
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        String worldName = event.getTo().getWorld().getName();

        if (ConfigManager.shouldIntercept(player, "anti-player-enter", worldName)) {
            // 玩家已经处于被禁止加入的世界
            if (event.getFrom().getWorld().getName().equals(worldName)) {
                if (!ConfigManager.getWorldConfig(worldName).worldEnterFallback.equals(worldName)) {
                    World world = Bukkit.getWorld(ConfigManager.getWorldConfig(worldName).worldEnterFallback);
                    if (world != null) {
                        player.teleport(world.getSpawnLocation());
                        ActionBar.sendActionBar(player, ConfigManager.getMessage(worldName, "anti-player-enter"));
                    } else {
                        WorldUtils.getInstance().getLogger().warning("将玩家 " + player.getName() + " 传出禁止进入的世界时发现 Fallback 世界不存在");
                    }
                }
                return;
            }

            event.setCancelled(true);
            ActionBar.sendActionBar(player, ConfigManager.getMessage(worldName, "anti-player-enter"));
        }
    }

    // 此事件在 Folia 上无效
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();

        // 修正玩家游戏模式
        checkPlayerGamemode(player, worldName);
        setPlayerCollision(player, worldName);
        sendEnterMessage(player, worldName);
    }
    
    public static void checkPlayerLocation(Player player, String worldName) {
        if (ConfigManager.isDisabledOnIt(worldName)) {
            return;
        }

        if (ConfigManager.shouldIntercept(player, "anti-player-enter", worldName)) {
            if (!ConfigManager.getWorldConfig(worldName).worldEnterFallback.equals(worldName)) {
                World world = Bukkit.getWorld(ConfigManager.getWorldConfig(worldName).worldEnterFallback);

                if (world != null) {
                    if (WorldUtils.RUNNING_FOLIA) {
                        // Folia 必须在玩家所在区域线程中操作位置
                        player.getScheduler().run(WorldUtils.getInstance(), task -> {
                            // 这里的代码现在在玩家所在的区域线程上安全执行
                            player.teleportAsync(world.getSpawnLocation());
                            ActionBar.sendActionBar(player, ConfigManager.getMessage(worldName, "anti-player-enter"));
                        }, null); // 无特殊的完成回调
                    } else {
                        // Paper 服务端处理方式
                        player.teleport(world.getSpawnLocation());
                        ActionBar.sendActionBar(player, ConfigManager.getMessage(worldName, "anti-player-enter"));
                    }
                } else {
                    WorldUtils.getInstance().getLogger().warning("将玩家 " + player.getName() + " 传出禁止进入的世界时发现 Fallback 世界不存在");
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();
        String worldName = player.getWorld().getName();
        Config worldConfig = ConfigManager.getWorldConfig(worldName);

        // 修正玩家游戏模式
        if (worldConfig.worldGamemode != null && worldConfig.forceWorldGamemode) {
            if (event.getNewGameMode() != worldConfig.worldGamemode && !player.hasPermission("wu.bypass.change-gamemode")) {
                // 阻止玩家修改游戏模式
                event.setCancelled(true);
                ActionBar.sendActionBar(player, ConfigManager.getMessage(worldName, "player-gamemode-change"));
            }
        }
    }

    public static void checkPlayerGamemode(Player player, String worldName) {
        Config worldConfig = ConfigManager.getWorldConfig(worldName);

        if (!player.hasPermission("wu.bypass.change-gamemode")) {
            if (worldConfig.worldGamemode == null) {
                if (player.getGameMode() != Bukkit.getDefaultGameMode()) {
                    // 重置玩家的游戏模式
                    player.setGameMode(Bukkit.getDefaultGameMode());
                }
            } else if (player.getGameMode() != worldConfig.worldGamemode) {
                // 设置玩家游戏模式
                player.setGameMode(worldConfig.worldGamemode);
                ActionBar.sendActionBar(player, ConfigManager.getMessage(worldName, "player-gamemode-change"));
            }
        }
    }

    public static void setPlayerCollision(Player player, String worldName) {
        Config worldConfig = ConfigManager.getWorldConfig(worldName);

        // WU 已在该世界 disable
        if (worldConfig == null) {
            player.setCollidable(true);
            return;
        }

        if (!ConfigManager.hasBypassPermission(player, worldName,"cancel-player-collision")) {
            player.setCollidable(!worldConfig.cancelPlayerCollision);
        }
    }

    public static void sendEnterMessage(Player player, String worldName) {
        Config worldConfig = ConfigManager.getWorldConfig(worldName);

        if (!worldConfig.enterChatMessage.isEmpty()) {
            player.sendMessage(MiniMessage.miniMessage().deserialize(worldConfig.enterChatMessage));
        }
        if (!worldConfig.enterActionBar.isEmpty()) {
            ActionBar.sendActionBar(player, MiniMessage.miniMessage().deserialize(worldConfig.enterActionBar));
        }
        if (!worldConfig.enterTitle.isEmpty() || !worldConfig.enterSubtitle.isEmpty()) {
            // 创建 Title 配置
            Title.Times times = Title.Times.times(
                    Duration.ofMillis(250),   // fadeIn（淡入）
                    Duration.ofSeconds(worldConfig.enterDuration),    // stay
                    Duration.ofMillis(250)    // fadeOut（淡出）
            );

            // 创建并发送 Title
            Title title = Title.title(
                    MiniMessage.miniMessage().deserialize(worldConfig.enterTitle),      // 主标题
                    MiniMessage.miniMessage().deserialize(worldConfig.enterSubtitle),      // 副标题
                    times
            );

            player.showTitle(title);
        }
    }

    // 常驻, 2s 一次
    public static void playerConstraintChecker() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            String worldName = player.getWorld().getName();

            // 修正玩家的位置
            checkPlayerLocation(player, worldName);

            // Folia 下 PlayerChangedWorldEvent 无效，所以在此检查世界切换
            if (WorldUtils.RUNNING_FOLIA && !playerLastWorld.get(player.getUniqueId()).equals(worldName)) {
                checkPlayerGamemode(player, worldName);
                setPlayerCollision(player, worldName);
                sendEnterMessage(player, worldName);
            }

            playerLastWorld.put(player.getUniqueId(), worldName);
        }
    }
}
