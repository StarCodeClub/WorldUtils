package net.xiaomu.worldutils.events;

import net.xiaomu.worldutils.Config;
import net.xiaomu.worldutils.ConfigManager;
import net.xiaomu.worldutils.utils.ActionBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.*;

public class WorldEvents implements Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (ConfigManager.shouldIntercept(player, "anti-world-edit")) {
            event.setCancelled(true);
            ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-world-edit"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (ConfigManager.shouldIntercept(player, "anti-world-edit")) {
            event.setCancelled(true);
            ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-world-edit"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerBucketFill(PlayerBucketFillEvent event) {
        Player player = event.getPlayer();
        if (ConfigManager.shouldIntercept(player, "anti-world-edit")) {
            event.setCancelled(true);
            ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-world-edit"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        if (ConfigManager.shouldIntercept(player, "anti-world-edit")) {
            event.setCancelled(true);
            ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-world-edit"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        String worldName = event.getLocation().getWorld().getName();
        Config config = ConfigManager.getWorldConfig(worldName);
        
        if (config != null && config.isProtectionEnabled("anti-explosion")) {
            event.blockList().clear();
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onHangingPlace(HangingPlaceEvent event) {
        Player player = event.getPlayer();
        if (player != null && ConfigManager.shouldIntercept(player, "anti-world-edit")) {
            event.setCancelled(true);
            ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-world-edit"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onHangingBreakByEntity(HangingBreakByEntityEvent event) {
        if (event.getRemover() instanceof Player) {
            Player player = (Player) event.getRemover();
            if (ConfigManager.shouldIntercept(player, "anti-world-edit")) {
                event.setCancelled(true);
                ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-world-edit"));
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            Player damager = (Player) event.getDamager();
            if (ConfigManager.shouldIntercept(damager, "anti-pvp")) {
                event.setCancelled(true);
                ActionBar.sendActionBar(damager, ConfigManager.getMessage(damager.getWorld().getName(), "anti-pvp"));
            }
        } else if (event.getDamager() instanceof Player) {
            Player damager = (Player) event.getDamager();
            if (ConfigManager.shouldIntercept(damager, "anti-attack-entity")) {
                event.setCancelled(true);
                ActionBar.sendActionBar(damager, ConfigManager.getMessage(damager.getWorld().getName(), "anti-attack-entity"));
            }
        }
    }
}
