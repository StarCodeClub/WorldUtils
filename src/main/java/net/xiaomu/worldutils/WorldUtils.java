package net.xiaomu.worldutils;

import io.papermc.paper.ServerBuildInfo;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.key.Key;
import net.xiaomu.worldutils.commands.WUCommander;
import net.xiaomu.worldutils.commands.WUTabCompleter;
import net.xiaomu.worldutils.events.PlayerBehaviorEvents;
import net.xiaomu.worldutils.events.SystemPlayerEvents;
import net.xiaomu.worldutils.events.WorldEvents;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class WorldUtils extends JavaPlugin {

    private static WorldUtils instance;
    private BukkitRunnable locationCheckTask;
    private ScheduledTask foliaCheckTask;
    public static final boolean RUNNING_FOLIA = ServerBuildInfo.buildInfo().isBrandCompatible(Key.key("papermc", "folia"));

    @Override
    public void onEnable() {
        instance = this;
        this.saveDefaultConfig();
        this.reloadConfig();

        // 注册主命令
        if (Bukkit.getPluginCommand("wu") != null) {
            Bukkit.getPluginCommand("wu").setExecutor(new WUCommander());
            Bukkit.getPluginCommand("wu").setTabCompleter(new WUTabCompleter());
        }

        Bukkit.getPluginManager().registerEvents(new WorldEvents(), this);
        Bukkit.getPluginManager().registerEvents(new PlayerBehaviorEvents(), this);
        Bukkit.getPluginManager().registerEvents(new SystemPlayerEvents(), this);

        if (RUNNING_FOLIA) {
            this.getLogger().info("WorldUtils is Running on Folia.");

            foliaCheckTask = this.getServer().getGlobalRegionScheduler().runAtFixedRate(this, task -> {
                SystemPlayerEvents.playerConstraintChecker();
            }, 20L, 40L);
        } else {
            locationCheckTask = new BukkitRunnable() {
                @Override
                public void run() {
                    SystemPlayerEvents.playerConstraintChecker();
                }
            };

            // 启动任务
            // 0 ticks 初始延迟, 200 ticks (10秒) 周期
            locationCheckTask.runTaskTimer(this, 20L, 40L);
        }
        this.getLogger().info("插件成功加载");
    }

    @Override
    public void onDisable() {
        if (foliaCheckTask != null) {
            foliaCheckTask.cancel();
        }

        if (locationCheckTask != null) {
            locationCheckTask.cancel();
        }
    }

    @Override
    public void reloadConfig() {
        super.reloadConfig();
        ConfigManager.reloadConfigs();
    }

    public static WorldUtils getInstance() {
        return instance;
    }
}
